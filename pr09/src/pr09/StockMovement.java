package pr09;

/** Запись о складском движении (неизменяемая). */
public record StockMovement(String itemCode, MovementType type, int quantity) {
    public StockMovement {
        if (itemCode == null || itemCode.isBlank() || type == null || quantity <= 0) {
            throw new IllegalArgumentException("некорректная запись движения");
        }
    }
}
