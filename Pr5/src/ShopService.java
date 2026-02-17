import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * ShopService - Transaction Script для обробки операцій магазину
 * Кожен метод - це окрема транзакція, яка виконується атомарно
 */
public class ShopService {
    private final List<Product> productCatalog;
    private final List<Order> orderHistory;

    public ShopService() {
        this.productCatalog = new ArrayList<>();
        this.orderHistory = new ArrayList<>();
        initializeCatalog();
    }

    /**
     * Ініціалізація каталогу товарів
     */
    private void initializeCatalog() {
        productCatalog.add(new Product("Ноутбук ASUS", 25000, 15));
        productCatalog.add(new Product("Смартфон Samsung", 12000, 30));
        productCatalog.add(new Product("Навушники Sony", 3500, 50));
        productCatalog.add(new Product("Клавіатура Logitech", 1500, 40));
        productCatalog.add(new Product("Миша Razer", 2000, 35));
        productCatalog.add(new Product("Монітор LG", 8000, 20));
    }

    /**
     * TRANSACTION SCRIPT: Додавання товару до кошика
     */
    public TransactionResult addToCart(ShoppingCart cart, UUID productId, int quantity) {
        try {
            // 1. Валідація вхідних даних
            if (quantity <= 0) {
                return TransactionResult.failure("Кількість повинна бути більше 0");
            }

            // 2. Пошук товару
            Product product = findProductById(productId);
            if (product == null) {
                return TransactionResult.failure("Товар не знайдено");
            }

            // 3. Перевірка наявності
            if (!product.isAvailable(quantity)) {
                return TransactionResult.failure(
                        String.format("Недостатньо товару. Доступно: %d шт.",
                                product.getStockQuantity()));
            }

            // 4. Додавання до кошика
            cart.addItem(product, quantity);

            return TransactionResult.success(
                    String.format("Товар '%s' додано до кошика", product.getName()),
                    null);

        } catch (Exception e) {
            return TransactionResult.failure("Помилка: " + e.getMessage());
        }
    }


    public TransactionResult checkout(String customerName, ShoppingCart cart) {
        List<Product> modifiedProducts = new ArrayList<>();
        List<Integer> originalQuantities = new ArrayList<>();

        try {
            // 1. Валідація
            if (customerName == null || customerName.trim().isEmpty()) {
                return TransactionResult.failure("Введіть ім'я клієнта");
            }

            if (cart.isEmpty()) {
                return TransactionResult.failure("Кошик порожній");
            }

            // 2. Перевірка наявності всіх товарів та резервування
            for (CartItem item : cart.getItems()) {
                Product product = findProductById(item.getProductId());

                if (product == null) {
                    rollbackStock(modifiedProducts, originalQuantities);
                    return TransactionResult.failure(
                            String.format("Товар '%s' не знайдено", item.getProductName()));
                }

                if (!product.isAvailable(item.getQuantity())) {
                    rollbackStock(modifiedProducts, originalQuantities);
                    return TransactionResult.failure(
                            String.format("Недостатньо товару '%s'. Доступно: %d, потрібно: %d",
                                    product.getName(), product.getStockQuantity(), item.getQuantity()));
                }

                // Зберігаємо оригінальну кількість для можливого відкату
                originalQuantities.add(product.getStockQuantity());
                modifiedProducts.add(product);

                // Зменшуємо залишок
                product.decreaseStock(item.getQuantity());
            }

            // 3. Створення замовлення
            Order order = new Order(customerName, cart.getItems());
            orderHistory.add(order);

            // 4. Очищення кошика
            cart.clear();

            return TransactionResult.success(
                    String.format("Замовлення #%s успішно створено!",
                            order.getId().toString().substring(0, 8)),
                    order);

        } catch (Exception e) {
            // Відкат транзакції у разі помилки
            rollbackStock(modifiedProducts, originalQuantities);
            return TransactionResult.failure("Помилка при оформленні: " + e.getMessage());
        }
    }

    /**
     * TRANSACTION SCRIPT: Скасування замовлення
     * Повертає товари на склад
     */
    public TransactionResult cancelOrder(UUID orderId) {
        try {
            // 1. Пошук замовлення
            Order order = findOrderById(orderId);
            if (order == null) {
                return TransactionResult.failure("Замовлення не знайдено");
            }

            // 2. Перевірка статусу
            if (order.getStatus() == OrderStatus.CANCELLED) {
                return TransactionResult.failure("Замовлення вже скасоване");
            }

            if (order.getStatus() == OrderStatus.PAID) {
                return TransactionResult.failure("Неможливо скасувати оплачене замовлення");
            }

            // 3. Повернення товарів на склад
            for (CartItem item : order.getItems()) {
                Product product = findProductById(item.getProductId());
                if (product != null) {
                    product.increaseStock(item.getQuantity());
                }
            }

            // 4. Зміна статусу
            order.cancel();

            return TransactionResult.success("Замовлення скасовано, товари повернуто на склад", order);

        } catch (Exception e) {
            return TransactionResult.failure("Помилка при скасуванні: " + e.getMessage());
        }
    }

    /**
     * TRANSACTION SCRIPT: Оплата замовлення
     */
    public TransactionResult payOrder(UUID orderId, double amount) {
        try {
            // 1. Пошук замовлення
            Order order = findOrderById(orderId);
            if (order == null) {
                return TransactionResult.failure("Замовлення не знайдено");
            }

            // 2. Перевірка статусу
            if (order.getStatus() != OrderStatus.PENDING) {
                return TransactionResult.failure(
                        "Замовлення не очікує оплати. Статус: " + order.getStatus().getDisplayName());
            }

            // 3. Перевірка суми
            if (amount < order.getTotalAmount()) {
                return TransactionResult.failure(
                        String.format("Недостатньо коштів. Потрібно: %.2f грн, надано: %.2f грн",
                                order.getTotalAmount(), amount));
            }

            // 4. Оплата
            order.markAsPaid();

            double change = amount - order.getTotalAmount();
            String message = change > 0
                    ? String.format("Оплата успішна! Решта: %.2f грн", change)
                    : "Оплата успішна!";

            return TransactionResult.success(message, order);

        } catch (Exception e) {
            return TransactionResult.failure("Помилка при оплаті: " + e.getMessage());
        }
    }

    /**
     * Відкат транзакції - повернення товарів на склад
     */
    private void rollbackStock(List<Product> products, List<Integer> originalQuantities) {
        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            int originalQty = originalQuantities.get(i);
            int currentQty = product.getStockQuantity();
            int diff = originalQty - currentQty;
            if (diff > 0) {
                product.increaseStock(diff);
            }
        }
    }

    private Product findProductById(UUID id) {
        return productCatalog.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    private Order findOrderById(UUID id) {
        return orderHistory.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<Product> getProductCatalog() {
        return new ArrayList<>(productCatalog);
    }

    public List<Order> getOrderHistory() {
        return new ArrayList<>(orderHistory);
    }
}