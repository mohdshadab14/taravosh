package learning._090_junit5_fundamentals.assignments;

import java.util.LinkedHashMap;
import java.util.Map;

public class ShoppingCart {

    private record Line(double unitPrice, int quantity) {}

    private final Map<String, Line> lines = new LinkedHashMap<>();
    private int discountPercent = 0;

    /** Adding an existing item increases its quantity. Price must be > 0 and quantity >= 1. */
    public void add(String item, double unitPrice, int quantity) {
        if (item == null || item.isBlank()) throw new IllegalArgumentException("item required");
        if (unitPrice <= 0) throw new IllegalArgumentException("price must be positive");
        if (quantity < 1) throw new IllegalArgumentException("quantity must be at least 1");
        lines.merge(item, new Line(unitPrice, quantity),
                (old, added) -> new Line(old.unitPrice(), old.quantity() + added.quantity()));
    }

    /** @return true if the item was in the cart */
    public boolean remove(String item) {
        return lines.remove(item) != null;
    }

    public void applyDiscount(int percent) {
        if (percent < 0 || percent > 100) throw new IllegalArgumentException("discount must be 0-100");
        this.discountPercent = percent;
    }

    public double getTotal() {
        double sum = 0;
        for (Line l : lines.values()) sum += l.unitPrice() * l.quantity();
        return sum * (100 - discountPercent) / 100.0;
    }

    public int itemCount() {
        int count = 0;
        for (Line l : lines.values()) count += l.quantity();
        return count;
    }

    public boolean isEmpty() { return lines.isEmpty(); }
}
