import java.util.UUID;


public class CartItem {
    private final UUID productId;
    private final String productName;
    private final double price;
    private int quantity;

    public CartItem(UUID productId, String productName, double price, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
    }

    public void increaseQuantity(int amount) {
        this.quantity += amount;
    }

    public double getTotalPrice() {
        return price * quantity;
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return String.format("%s x%d - %.2f грн (Разом: %.2f грн)",
                productName, quantity, price, getTotalPrice());
    }
}