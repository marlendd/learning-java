import java.util.*;

interface IVehicle {
    double getPrice();
    double getFuelConsumption();
    double getMaxSpeed();
    String getModel();
}

abstract class PassengerCar implements IVehicle {
    private String model;
    private double price;
    private double fuelConsumption;
    private double maxSpeed;

    public PassengerCar(String model, double price, double fuelConsumption, double maxSpeed) {
        this.model = model;
        this.price = price;
        this.fuelConsumption = fuelConsumption;
        this.maxSpeed = maxSpeed;
    }

    public String getModel() { return model; }
    public double getPrice() { return price; }
    public double getFuelConsumption() { return fuelConsumption; }
    public double getMaxSpeed() { return maxSpeed; }

    public void setModel(String model) { this.model = model; }
    public void setPrice(double price) { this.price = price; }
    public void setFuelConsumption(double fuelConsumption) { this.fuelConsumption = fuelConsumption; }
    public void setMaxSpeed(double maxSpeed) { this.maxSpeed = maxSpeed; }

    @Override
    public String toString() {
        return model + ": $" + price + ", Расход топлива: " + fuelConsumption + " л/100км, Скорость: " + maxSpeed + " км/ч";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PassengerCar other = (PassengerCar) obj;
        return model.equals(other.model);
    }

    @Override
    public int hashCode() {
        return model.hashCode(); // Хэш-код на основе model для HashSet
    }

    public abstract String getCarType();
}

class Sedan extends PassengerCar {
    public Sedan(String model, double price, double fuelConsumption, double maxSpeed) {
        super(model, price, fuelConsumption, maxSpeed);
    }

    @Override
    public String getCarType() { return "Седан"; }
}

class Hatchback extends PassengerCar {
    public Hatchback(String model, double price, double fuelConsumption, double maxSpeed) {
        super(model, price, fuelConsumption, maxSpeed);
    }

    @Override
    public String getCarType() { return "Хэтчбек"; }
}

class TaxiPark {
    private Set<PassengerCar> cars = new HashSet<>();

    public void addCar(PassengerCar car) {
        cars.add(car);
    }

    public double getTotalCost() {
        double total = 0.0;
        for (PassengerCar car : cars) {
            total += car.getPrice();
        }
        return total;
    }

    public List<PassengerCar> sortByFuelConsumptionWithHashSet() {
        List<PassengerCar> sortedCars = new ArrayList<>(cars);
        sortedCars.sort((car1, car2) -> Double.compare(car1.getFuelConsumption(), car2.getFuelConsumption()));
        return sortedCars;
    }

    public List<PassengerCar> findCarsBySpeedRange(double minSpeed, double maxSpeed) {
        List<PassengerCar> result = new ArrayList<>();
        for (PassengerCar car : cars) {
            if (car.getMaxSpeed() >= minSpeed && car.getMaxSpeed() <= maxSpeed) {
                result.add(car);
            }
        }
        return result;
    }

    public void printCars() {
        for (PassengerCar car : cars) {
            System.out.println(car.getCarType() + " - " + car);
        }
    }
}

public class lab1 {
    public static void main(String[] args) {
        TaxiPark park = new TaxiPark();

        // Добавляем автомобили, включая дубликат по model
        park.addCar(new Sedan("Toyota Camry", 25000, 7.5, 180));
        park.addCar(new Hatchback("Volkswagen Golf", 20000, 6.0, 160));
        park.addCar(new Sedan("Honda Accord", 28000, 8.0, 190));
        park.addCar(new Sedan("Toyota Camry", 26000, 7.8, 185));

        System.out.println("Все автомобили:");
        park.printCars();

        System.out.println("\nОбщая стоимость: $" + park.getTotalCost());

        System.out.println("\nАвтомобили, отсортированные по расходу топлива (HashSet):");
        List<PassengerCar> sortedCars = park.sortByFuelConsumptionWithHashSet();
        for (PassengerCar car : sortedCars) {
            System.out.println(car.getCarType() + " - " + car);
        }

        Scanner scanner = new Scanner(System.in);
        System.out.println("\nВведите минимальную скорость:");
        double minSpeed = scanner.nextDouble();
        System.out.println("Введите максимальную скорость:");
        double maxSpeed = scanner.nextDouble();

        System.out.println("\nАвтомобили в диапазоне скоростей [" + minSpeed + ", " + maxSpeed + "]:");
        for (PassengerCar car : park.findCarsBySpeedRange(minSpeed, maxSpeed)) {
            System.out.println(car.getCarType() + " - " + car);
        }
    }
}
