import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;


public class Order {
    private final UUID id;
    private final String customerName;
    private final List<CartItem> items;
    private final double totalAmount;
    private OrderStatus status;
    private final LocalDateTime createdAt;

    public Order(String customerName, List<CartItem> items) {
        this.id = UUID.randomUUID();
        this.customerName = customerName;
        this.items = new ArrayList<>(items);
        this.totalAmount = calculateTotal(items);
        this.status = OrderStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    private double calculateTotal(List<CartItem> items) {
        return items.stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }

    public void markAsPaid() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Тільки очікуючі замовлення можна оплатити");
        }
        this.status = OrderStatus.PAID;
    }

    public void cancel() {
        if (status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Замовлення вже скасоване");
        }
        if (status == OrderStatus.PAID) {
            throw new IllegalStateException("Неможливо скасувати оплачене замовлення");
        }
        this.status = OrderStatus.CANCELLED;
    }

    public UUID getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("Замовлення #%s\n" +
                        "Клієнт: %s\n" +
                        "Дата: %s\n" +
                        "Статус: %s\n" +
                        "Сума: %.2f грн\n" +
                        "Товарів: %d",
                id.toString().substring(0, 8),
                customerName,
                createdAt.format(formatter),
                status.getDisplayName(),
                totalAmount,
                items.size());
    }
}