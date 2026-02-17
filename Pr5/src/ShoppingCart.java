import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class ShoppingCart {
    private final List<CartItem> items;

    public ShoppingCart() {
        this.items = new ArrayList<>();
    }


    public void addItem(Product product, int quantity) {
        for (CartItem item : items) {
            if (item.getProductId().equals(product.getId())) {
                item.increaseQuantity(quantity);
                return;
            }
        }

        // Додаємо новий товар
        items.add(new CartItem(
                product.getId(),
                product.getName(),
                product.getPrice(),
                quantity
        ));
    }


    public void removeItem(UUID productId) {
        items.removeIf(item -> item.getProductId().equals(productId));
    }


    public void clear() {
        items.clear();
    }


    public double calculateTotal() {
        return items.stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }


    public boolean isEmpty() {
        return items.isEmpty();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items);
    }

    public int getItemCount() {
        return items.size();
    }
}