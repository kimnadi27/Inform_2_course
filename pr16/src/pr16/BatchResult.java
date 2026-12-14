package pr16;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

/** Потокобезопасные агрегаты пакетной обработки. */
public class BatchResult {
    private final AtomicInteger successCount = new AtomicInteger();
    private final LongAdder totalWords = new LongAdder();
    private final ConcurrentMap<String, String> errors = new ConcurrentHashMap<>();

    public void registerSuccess(ProcessingResult r) {
        successCount.incrementAndGet();          // вместо небезопасного count++
        totalWords.add(r.words());
    }

    public void registerError(String documentId, String reason) {
        errors.put(documentId, reason);
    }

    public int getSuccessCount() { return successCount.get(); }
    public long getTotalWords() { return totalWords.sum(); }
    public int getErrorCount() { return errors.size(); }
    /** Копия ошибок, отсортированная по id документа, — детерминированный вывод. */
    public Map<String, String> getErrors() { return new TreeMap<>(errors); }

    @Override public String toString() {
        return "успешно: " + getSuccessCount() + ", ошибок: " + getErrorCount() + ", слов: " + getTotalWords();
    }
}
