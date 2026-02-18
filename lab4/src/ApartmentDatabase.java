// src/ApartmentDatabase.java
import java.util.ArrayList;
import java.util.List;

public class ApartmentDatabase {
    private List<Apartment> apartments = new ArrayList<>();

    public ApartmentDatabase() {
        apartments.add(new Apartment("ул. Ленина, 10", 5_500_000));
        apartments.add(new Apartment("пр. Мира, 25", 7_200_000));
        apartments.add(new Apartment("ул. Гагарина, 5", 4_800_000));
        apartments.add(new Apartment("ул. Пушкина, 12", 6_100_000));
        apartments.add(new Apartment("пер. Солнечный, 3", 3_900_000));
    }

    public List<Apartment> findByMaxPrice(double maxPrice) {
        return apartments.stream()
                .filter(a -> a.getPrice() <= maxPrice)
                .sorted((a1, a2) -> Double.compare(a1.getPrice(), a2.getPrice()))
                .toList();
    }
}