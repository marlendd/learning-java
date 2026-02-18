import java.io.Serializable;

public class Apartment implements Serializable {
    private String address;
    private double price;

    public Apartment(String address, double price) {
        this.address = address;
        this.price = price;
    }

    public String getAddress() { return address; }
    public double getPrice() { return price; }

    @Override
    public String toString() {
        return String.format("Адрес: %s | Цена: %.2f руб.", address, price);
    }
}