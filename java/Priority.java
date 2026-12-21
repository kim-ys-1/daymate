public enum Priority {
    HIGH,
    MEDIUM,
    LOW;

    public String getLabel() {
        return switch (this) {
            case HIGH -> "높음";
            case MEDIUM -> "중간";
            case LOW -> "낮음";
        };
    }
}
