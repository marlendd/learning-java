import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Cache<K, V> {
    private final long maxSizeBytes;
    private final Map<K, CacheEntry<V>> cache;
    private final LinkedList<K> accessOrder;
    private final ReentrantReadWriteLock lock;
    private final Thread cleanupThread;
    private volatile boolean running;
    private long currentSizeBytes;
    private final long cleanupIntervalMs;

    private static class CacheEntry<V> {
        final V value;
        final long expiryTime;
        final long sizeBytes;

        CacheEntry(V value, long ttlMillis, long sizeBytes) {
            this.value = value;
            this.expiryTime = System.currentTimeMillis() + ttlMillis;
            this.sizeBytes = sizeBytes;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    public Cache(long maxSizeBytes) {
        this(maxSizeBytes, 1000);
    }

    public Cache(long maxSizeBytes, long cleanupIntervalMs) {
        this.maxSizeBytes = maxSizeBytes;
        this.cleanupIntervalMs = cleanupIntervalMs;
        this.cache = new HashMap<>();
        this.accessOrder = new LinkedList<>();
        this.lock = new ReentrantReadWriteLock();
        this.currentSizeBytes = 0;
        this.running = true;

        // Создаем и запускаем демон-поток
        this.cleanupThread = new Thread(this::cleanupTask);
        this.cleanupThread.setDaemon(true);
        this.cleanupThread.setName("Cache-Cleanup-Daemon");
        this.cleanupThread.start();

        System.out.printf("Кэш создан (макс. размер: %d байт, очистка каждые: %dms)%n",
                maxSizeBytes, cleanupIntervalMs);
    }

    private long estimateSize(Object obj) {
        if (obj == null) return 0;

        // Для строк: длина * 2 байта (UTF-16) + оверхеад
        if (obj instanceof String) {
            return ((String) obj).length() * 2L + 40;
        }

        // Примитивные типы
        if (obj instanceof Integer) return 16;
        if (obj instanceof Long) return 24;
        if (obj instanceof Double) return 24;
        if (obj instanceof Boolean) return 16;

        // По умолчанию - консервативная оценка
        return 64; // Средний размер небольшого объекта
    }

    public void put(K key, V value, long ttlMillis) {
        if (key == null) {
            throw new NullPointerException("Ключ не может быть null");
        }

        if (value == null) {
            throw new NullPointerException("Значение не может быть null");
        }

        if (ttlMillis <= 0) {
            throw new IllegalArgumentException("TTL должен быть положительным");
        }

        // Оцениваем размер записи
        long keySize = estimateSize(key);
        long valueSize = estimateSize(value);
        long entrySize = keySize + valueSize + 32;

        lock.writeLock().lock();
        try {
            // Удаляем просроченные записи
            removeExpiredEntries();

            // Если запись слишком большая для пустого кэша
            if (entrySize > maxSizeBytes) {
                throw new IllegalArgumentException("Запись слишком большая для кэша");
            }

            // Освобождаем место, если нужно
            while (currentSizeBytes + entrySize > maxSizeBytes && !accessOrder.isEmpty()) {
                removeLRUEntry();
            }

            if (currentSizeBytes + entrySize > maxSizeBytes) {
                throw new IllegalStateException("Не удалось освободить достаточно места");
            }

            // Если ключ уже существует - удаляем старую версию
            CacheEntry<V> oldEntry = cache.get(key);
            if (oldEntry != null) {
                currentSizeBytes -= oldEntry.sizeBytes;
                accessOrder.remove(key);
            }

            // Добавляем новую запись
            CacheEntry<V> newEntry = new CacheEntry<>(value, ttlMillis, entrySize);
            cache.put(key, newEntry);
            accessOrder.addFirst(key);
            currentSizeBytes += entrySize;

            System.out.printf("[Cache] Добавлено: %s (TTL: %dms, размер: %d байт, всего: %d/%d)%n",
                    key, ttlMillis, entrySize, currentSizeBytes, maxSizeBytes);

        } finally {
            lock.writeLock().unlock();
        }
    }

    public V get(K key) {
        lock.writeLock().lock();
        try {
            CacheEntry<V> entry = cache.get(key);

            if (entry == null) {
                return null;
            }

            if (entry.isExpired()) {
                removeEntry(key, entry);
                System.out.printf("[Cache] Просрочено и удалено: %s%n", key);
                return null;
            }

            // Обновляем порядок доступа (LRU)
            accessOrder.remove(key);
            accessOrder.addFirst(key);

            System.out.printf("[Cache] Доступ к: %s (осталось TTL: %dms)%n",
                    key, entry.expiryTime - System.currentTimeMillis());

            return entry.value;
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void removeEntry(K key, CacheEntry<V> entry) {
        cache.remove(key);
        accessOrder.remove(key);
        currentSizeBytes -= entry.sizeBytes;
        if (currentSizeBytes < 0) currentSizeBytes = 0;
    }

    private boolean removeLRUEntry() {
        if (accessOrder.isEmpty()) return false;

        K lruKey = accessOrder.removeLast();
        CacheEntry<V> lruEntry = cache.remove(lruKey);

        if (lruEntry != null) {
            currentSizeBytes -= lruEntry.sizeBytes;
            System.out.printf("[Cache] Вытеснен LRU: %s (размер: %d байт)%n",
                    lruKey, lruEntry.sizeBytes);
            return true; // Удалили успешно
        }
        return false; // Запись уже удалена (гонка с демон-потоком)
    }

    private void removeExpiredEntries() {
        Iterator<Map.Entry<K, CacheEntry<V>>> iterator = cache.entrySet().iterator();
        int removedCount = 0;
        long freedBytes = 0;

        while (iterator.hasNext()) {
            Map.Entry<K, CacheEntry<V>> entry = iterator.next();
            if (entry.getValue().isExpired()) {
                freedBytes += entry.getValue().sizeBytes;
                accessOrder.remove(entry.getKey());
                iterator.remove();
                removedCount++;
            }
        }

        if (removedCount > 0) {
            currentSizeBytes -= freedBytes;
            if (currentSizeBytes < 0) currentSizeBytes = 0;
        }
    }


    private void cleanupTask() {
        System.out.println("[Демон-поток] Запущен");

        try {
            while (running) {
                Thread.sleep(cleanupIntervalMs);

                lock.writeLock().lock();
                try {
                    int initialSize = cache.size();
                    long initialBytes = currentSizeBytes;

                    removeExpiredEntries();

                    int removed = initialSize - cache.size();
                    long freed = initialBytes - currentSizeBytes;

                    if (removed > 0) {
                        System.out.printf("[Демон-поток] Удалено %d записей, " +
                                        "освобождено %d байт. Осталось: %d записей, %d/%d байт%n",
                                removed, freed, cache.size(), currentSizeBytes, maxSizeBytes);
                    }

                } finally {
                    lock.writeLock().unlock();
                }
            }
        } catch (InterruptedException e) {
            System.out.println("[Демон-поток] Получен запрос на прерывание");
        }

        // Финальная очистка
        System.out.println("[Демон-поток] Выполняю финальную очистку...");
        lock.writeLock().lock();
        try {
            int initialSize = cache.size();
            removeExpiredEntries();
            if (cache.size() < initialSize) {
                System.out.printf("[Демон-поток] Финальная очистка: удалено %d записей%n",
                        initialSize - cache.size());
            }
        } finally {
            lock.writeLock().unlock();
        }

        System.out.println("[Демон-поток] Завершен");
    }


    public void shutdown() {
        System.out.println("[Cache] Запрос на остановку...");
        running = false;
        cleanupThread.interrupt();

        // Ждем завершения потока
        try {
            cleanupThread.join(2000);
            if (cleanupThread.isAlive()) {
                System.out.println("[Cache] Внимание: демон-поток все еще активен!");
            } else {
                System.out.println("[Cache] Успешно остановлен");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Cache] Ожидание прервано");
        }
    }

    // Метод для принудительной очистки
    public void forceCleanup() {
        lock.writeLock().lock();
        try {
            int initialSize = cache.size();
            removeExpiredEntries();
            int removed = initialSize - cache.size();
            System.out.printf("[Cache] Принудительная очистка: удалено %d записей%n", removed);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void remove(K key) {
        lock.writeLock().lock();
        try {
            CacheEntry<V> entry = cache.get(key);
            if (entry != null) {
                removeEntry(key, entry);
                System.out.printf("[Cache] Удалено вручную: %s%n", key);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public int size() {
        lock.readLock().lock();
        try {
            return cache.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    public int getExpiredCount() {
        lock.readLock().lock();
        try {
            int count = 0;
            for (CacheEntry<V> entry : cache.values()) {
                if (entry.isExpired()) {
                    count++;
                }
            }
            return count;
        } finally {
            lock.readLock().unlock();
        }
    }

    public long getCurrentSizeBytes() {
        lock.readLock().lock();
        try {
            return currentSizeBytes;
        } finally {
            lock.readLock().unlock();
        }
    }

    public boolean isRunning() {
        return running;
    }

    public Thread.State getCleanupThreadState() {
        return cleanupThread.getState();
    }

    public void printStats() {
        lock.readLock().lock();
        try {
            System.out.println("\n=== Статистика кэша ===");
            System.out.printf("Записей: %d (просрочено: %d)%n",
                    cache.size(), getExpiredCount());
            System.out.printf("Размер: %d / %d байт (%.1f%%)%n",
                    currentSizeBytes, maxSizeBytes,
                    (double) currentSizeBytes / maxSizeBytes * 100);
            System.out.printf("Демон-поток активен: %s%n", running);
            System.out.printf("Состояние потока: %s%n", cleanupThread.getState());

            // Вывод содержимого кэша
            if (!cache.isEmpty()) {
                System.out.println("\nСодержимое кэша:");
                for (Map.Entry<K, CacheEntry<V>> entry : cache.entrySet()) {
                    long remainingTTL = entry.getValue().expiryTime - System.currentTimeMillis();
                    boolean expired = remainingTTL <= 0;
                    System.out.printf("  %s -> %s (TTL: %dms, размер: %d байт, %s)%n",
                            entry.getKey(), entry.getValue().value,
                            remainingTTL, entry.getValue().sizeBytes,
                            expired ? "ПРОСРОЧЕНО" : "активно");
                }
            }

            System.out.println("=====================\n");
        } finally {
            lock.readLock().unlock();
        }
    }


    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Демонстрация кэша с демон-потоком ===\n");


        Cache<String, String> cache = new Cache<>(512, 500);

        // 1. Добавляем записи с разным TTL
        System.out.println("\n1. Добавление записей:");
        cache.put("user:1", "Алексей", 2000);  // 2 секунды
        cache.put("user:2", "Мария", 4000);    // 4 секунды
        cache.put("user:3", "Иван", 1000);     // 1 секунда

        cache.printStats();

        // 2. Читаем данные
        System.out.println("\n2. Чтение данных:");
        System.out.println("user:1 -> " + cache.get("user:1"));
        System.out.println("user:2 -> " + cache.get("user:2"));

        // 3. Добавляем большую запись (должна вытеснить LRU)
        System.out.println("\n3. Добавление большой записи:");
        cache.put("big:data", "Большая строка для теста", 3000);

        cache.printStats();

        // 4. Ждем, пока демон-поток выполнит очистку
        System.out.println("\n4. Ожидание фоновой очистки (2.5 секунды)...");
        Thread.sleep(2500);

        System.out.println("\nПосле 2.5 секунд ожидания:");
        cache.printStats();

        // 5. Добавляем временные записи
        System.out.println("\n5. Добавление временных записей (TTL 800ms):");
        cache.put("temp:1", "Временные данные 1", 800);
        cache.put("temp:2", "Временные данные 2", 800);

        System.out.println("Размер до очистки: " + cache.size());

        // 6. Ждем истечения TTL временных записей
        Thread.sleep(1200); // Ждем больше 800ms

        System.out.println("\n6. Проверка после истечения TTL:");
        System.out.println("temp:1 -> " + cache.get("temp:1"));
        System.out.println("temp:2 -> " + cache.get("temp:2"));

        // 7. Принудительная очистка
        System.out.println("\n7. Принудительная очистка:");
        cache.forceCleanup();

        cache.printStats();

        // 8. Останавливаем кэш
        System.out.println("\n8. Остановка кэша:");
        cache.shutdown();

        System.out.println("\n=== Демонстрация завершена ===");
    }
}