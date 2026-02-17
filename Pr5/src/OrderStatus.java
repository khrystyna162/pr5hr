public enum OrderStatus {
    PENDING("Очікує оплати"),
    PAID("Оплачено"),
    CANCELLED("Скасовано");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}