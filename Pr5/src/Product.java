import java.util.UUID;

/**
 * Клас Product - товар в інтернет-магазині
 */
public class Product {
    private final UUID id;
    private String name;
    private double price;
    private int stockQuantity;

    public Product(String name, double price, int stockQuantity) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    /**
     * Перевірка наявності товару
     */
    public boolean isAvailable(int quantity) {
        return stockQuantity >= quantity;
    }

    /**
     * Зменшення залишку товару
     */
    public void decreaseStock(int quantity) {
        if (!isAvailable(quantity)) {
            throw new IllegalStateException(
                    String.format("Недостатньо товару '%s'. Доступно: %d, запитано: %d",
                            name, stockQuantity, quantity));
        }
        this.stockQuantity -= quantity;
    }


    public void increaseStock(int quantity) {
        this.stockQuantity += quantity;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return String.format("%s - %.2f грн (На складі: %d шт.)", name, price, stockQuantity);
    }
}