import java.util.List;
import java.util.Scanner;
import java.util.UUID;


public class OnlineShopDemo {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ShopService shopService = new ShopService();
    private static final ShoppingCart cart = new ShoppingCart();
    private static String customerName = "";

    public static void main(String[] args) {
        printHeader("ІНТЕРНЕТ-МАГАЗИН - TRANSACTION SCRIPT");

        System.out.println("✓ Систему ініціалізовано");
        System.out.println("✓ Каталог товарів завантажено: " + shopService.getProductCatalog().size() + " шт.");
        System.out.println();

        // Введення імені клієнта
        System.out.print("Введіть ваше ім'я: ");
        customerName = scanner.nextLine().trim();
        System.out.println("\nВітаємо, " + customerName + "! 🛒\n");

        // Головне меню
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Ваш вибір: ");

            switch (choice) {
                case 1 -> viewCatalog();
                case 2 -> addToCart();
                case 3 -> viewCart();
                case 4 -> removeFromCart();
                case 5 -> checkout();
                case 6 -> viewOrders();
                case 7 -> manageOrder();
                case 8 -> {
                    System.out.println("\nДякуємо за покупки! До побачення! 👋");
                    running = false;
                }
                default -> System.out.println("❌ Невірний вибір!\n");
            }
        }

        scanner.close();
        printFooter();
    }

    private static void viewCatalog() {
        printHeader("КАТАЛОГ ТОВАРІВ");

        List<Product> products = shopService.getProductCatalog();
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            System.out.printf("%d. %s\n", i + 1, p);
        }
        System.out.println();
    }

    private static void addToCart() {
        printHeader("ДОДАТИ ДО КОШИКА");

        viewCatalog();

        int productNum = readInt("Номер товару (0 - скасувати): ");
        if (productNum == 0) {
            System.out.println();
            return;
        }

        List<Product> products = shopService.getProductCatalog();
        if (productNum < 1 || productNum > products.size()) {
            System.out.println("❌ Невірний номер товару\n");
            return;
        }

        Product product = products.get(productNum - 1);
        int quantity = readInt("Кількість: ");

        // Transaction Script: AddToCart
        TransactionResult result = shopService.addToCart(cart, product.getId(), quantity);

        if (result.isSuccess()) {
            System.out.println("✅ " + result.getMessage());
        } else {
            System.out.println("❌ " + result.getMessage());
        }
        System.out.println();
    }

    private static void viewCart() {
        printHeader("ВАШ КОШИК");

        if (cart.isEmpty()) {
            System.out.println("Кошик порожній\n");
            return;
        }

        List<CartItem> items = cart.getItems();
        for (int i = 0; i < items.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, items.get(i));
        }

        System.out.println("\n" + "─".repeat(50));
        System.out.printf("Всього товарів: %d\n", cart.getItemCount());
        System.out.printf("Загальна сума: %.2f грн\n", cart.calculateTotal());
        System.out.println();
    }

    private static void removeFromCart() {
        if (cart.isEmpty()) {
            System.out.println("\n❌ Кошик порожній\n");
            return;
        }

        viewCart();

        int itemNum = readInt("Номер товару для видалення (0 - скасувати): ");
        if (itemNum == 0) {
            System.out.println();
            return;
        }

        List<CartItem> items = cart.getItems();
        if (itemNum < 1 || itemNum > items.size()) {
            System.out.println("❌ Невірний номер\n");
            return;
        }

        CartItem item = items.get(itemNum - 1);
        cart.removeItem(item.getProductId());
        System.out.println("✅ Товар видалено з кошика\n");
    }

    private static void checkout() {
        printHeader("ОФОРМЛЕННЯ ЗАМОВЛЕННЯ");

        if (cart.isEmpty()) {
            System.out.println("❌ Кошик порожній\n");
            return;
        }

        viewCart();

        System.out.print("Підтвердити замовлення? (так/ні): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (!confirm.equals("так") && !confirm.equals("yes") && !confirm.equals("y")) {
            System.out.println("❌ Оформлення скасовано\n");
            return;
        }

        // Transaction Script: Checkout
        System.out.println("\n🔄 Обробка замовлення...");
        TransactionResult result = shopService.checkout(customerName, cart);

        if (result.isSuccess()) {
            System.out.println("✅ " + result.getMessage());
            System.out.println("\nДеталі замовлення:");
            System.out.println(result.getOrder());
            System.out.println("\nСтатус: Очікує оплати");
            System.out.println("Для оплати оберіть пункт меню '7. Управління замовленнями'\n");
        } else {
            System.out.println("❌ " + result.getMessage());
            System.out.println("Транзакцію відкочено, товари повернуто на склад\n");
        }
    }

    private static void viewOrders() {
        printHeader("ІСТОРІЯ ЗАМОВЛЕНЬ");

        List<Order> orders = shopService.getOrderHistory();

        if (orders.isEmpty()) {
            System.out.println("Замовлень поки немає\n");
            return;
        }

        for (int i = 0; i < orders.size(); i++) {
            System.out.printf("\n%d. %s\n", i + 1, "─".repeat(50));
            System.out.println(orders.get(i));

            System.out.println("\nТовари:");
            for (CartItem item : orders.get(i).getItems()) {
                System.out.println("  • " + item);
            }
        }
        System.out.println();
    }

    private static void manageOrder() {
        List<Order> orders = shopService.getOrderHistory();

        if (orders.isEmpty()) {
            System.out.println("\n❌ Замовлень поки немає\n");
            return;
        }

        viewOrders();

        int orderNum = readInt("Номер замовлення (0 - назад): ");
        if (orderNum == 0) {
            System.out.println();
            return;
        }

        if (orderNum < 1 || orderNum > orders.size()) {
            System.out.println("❌ Невірний номер\n");
            return;
        }

        Order order = orders.get(orderNum - 1);

        printHeader("УПРАВЛІННЯ ЗАМОВЛЕННЯМ");
        System.out.println(order);
        System.out.println("\n1. Оплатити замовлення");
        System.out.println("2. Скасувати замовлення");
        System.out.println("0. Назад");

        int action = readInt("\nДія: ");

        switch (action) {
            case 1 -> payOrder(order);
            case 2 -> cancelOrder(order);
        }
    }

    private static void payOrder(Order order) {
        printHeader("ОПЛАТА ЗАМОВЛЕННЯ");

        System.out.println("Сума до оплати: " + order.getTotalAmount() + " грн");
        double amount = readDouble("Внесіть суму: ");

        // Transaction Script: PayOrder
        TransactionResult result = shopService.payOrder(order.getId(), amount);

        if (result.isSuccess()) {
            System.out.println("✅ " + result.getMessage());
        } else {
            System.out.println("❌ " + result.getMessage());
        }
        System.out.println();
    }

    private static void cancelOrder(Order order) {
        System.out.print("\nВи впевнені? (так/ні): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (!confirm.equals("так") && !confirm.equals("yes") && !confirm.equals("y")) {
            System.out.println("❌ Скасування відмінено\n");
            return;
        }

        // Transaction Script: CancelOrder
        TransactionResult result = shopService.cancelOrder(order.getId());

        if (result.isSuccess()) {
            System.out.println("✅ " + result.getMessage());
        } else {
            System.out.println("❌ " + result.getMessage());
        }
        System.out.println();
    }

    private static void printMainMenu() {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║         ГОЛОВНЕ МЕНЮ                   ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║ 1. Переглянути каталог                 ║");
        System.out.println("║ 2. Додати товар до кошика              ║");
        System.out.println("║ 3. Переглянути кошик                   ║");
        System.out.println("║ 4. Видалити товар з кошика             ║");
        System.out.println("║ 5. Оформити замовлення                 ║");
        System.out.println("║ 6. Історія замовлень                   ║");
        System.out.println("║ 7. Управління замовленнями             ║");
        System.out.println("║ 8. Вихід                               ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Будь ласка, введіть число!");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = scanner.nextLine().trim();
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Будь ласка, введіть число!");
            }
        }
    }

    private static void printHeader(String title) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("  " + title);
        System.out.println("=".repeat(70) + "\n");
    }

    private static void printFooter() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("  ДЯКУЄМО ЗА ПОКУПКИ!");
        System.out.println("=".repeat(70) + "\n");
    }
}
