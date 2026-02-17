public class TransactionResult {
    private final boolean success;
    private final String message;
    private final Order order;

    private TransactionResult(boolean success, String message, Order order) {
        this.success = success;
        this.message = message;
        this.order = order;
    }

    public static TransactionResult success(String message, Order order) {
        return new TransactionResult(true, message, order);
    }

    public static TransactionResult failure(String message) {
        return new TransactionResult(false, message, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Order getOrder() {
        return order;
    }
}