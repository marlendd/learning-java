// src/ApartmentClient.java
import java.io.*;
import java.net.*;
import java.util.List;
import java.util.Scanner;

public class ApartmentClient {
    private static final String HOST = "localhost";
    private static final int PORT = 12345;
    private static final double MIN_PRICE = 0;
    private static final double MAX_PRICE = 50_000_000;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Клиент поиска квартир запущен.");
        System.out.println("Введите 'выход' для завершения.\n");

        while (true) {
            System.out.print("Макс. сумма (руб): ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("выход")) {
                System.out.println("Клиент завершён.");
                break;
            }


            if (!isValidPrice(input)) {
                continue;
            }

            double maxPrice = Double.parseDouble(input);

            try {
                List<Apartment> result = search(maxPrice);

                System.out.println("\nНайдено: " + result.size() + " квартир(ы)");
                if (result.isEmpty()) {
                    System.out.println("Квартир по вашему бюджету не найдено.");
                } else {
                    result.forEach(System.out::println);
                }
                System.out.println();

            } catch (Exception e) {
                System.out.println("Ошибка связи: " + e.getMessage() + "\n");
            }
        }
        scanner.close();
    }


    private static boolean isValidPrice(String input) {

        if (input.isEmpty()) {
            System.out.println("Ошибка: введите сумму!");
            return false;
        }


        double price;
        try {
            price = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите корректное число!");
            return false;
        }


        if (price <= MIN_PRICE) {
            System.out.println("Ошибка: сумма должна быть больше 0!");
            return false;
        }


        if (price > MAX_PRICE) {
            System.out.printf("Ошибка: сумма не должна превышать %.0f руб.!\n", MAX_PRICE);
            return false;
        }

        return true;
    }

    private static List<Apartment> search(double maxPrice) throws Exception {
        try (Socket socket = new Socket(HOST, PORT);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            out.writeObject(maxPrice);
            out.flush();

            return (List<Apartment>) in.readObject();  // Это выполнится ДО закрытия
        }
    }
}