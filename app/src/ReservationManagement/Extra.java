package ReservationManagement;

import exceptions.InvalidDetailsException;

/** An optional extra the guest pays for, such as breakfast or parking. Charged once per stay. */
public class Extra {
    private final String name;
    private final double price;

    public Extra(String name, double price) {
        if (name == null || name.isBlank()) throw new InvalidDetailsException("Extra name is required.");
        if (price < 0) throw new InvalidDetailsException("Extra price cannot be negative.");
        this.name = name.trim();
        this.price = price;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }

    @Override
    public String toString() {
        return name + " (" + String.format("%.2f", price) + ")";
    }
}
