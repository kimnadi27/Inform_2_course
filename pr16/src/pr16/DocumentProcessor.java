package pr16;

/** Обработка одного документа: условно долгая операция подсчёта слов. */
public class DocumentProcessor {
    private final long delayMillis;

    public DocumentProcessor(long delayMillis) {
        this.delayMillis = delayMillis;
    }

    public ProcessingResult process(Document d) throws InterruptedException {
        Thread.sleep(delayMillis);                       // имитация длительной обработки
        if (d.content() == null || d.content().isBlank()) {
            throw new IllegalArgumentException("документ " + d.id() + " пуст");
        }
        if (d.content().contains("#CORRUPTED")) {
            throw new IllegalStateException("документ " + d.id() + " повреждён");
        }
        return new ProcessingResult(d.id(), d.content().trim().split("\\s+").length);
    }
}
