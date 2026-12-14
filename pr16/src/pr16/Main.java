package pr16;

import java.util.ArrayList;
import java.util.List;

/** Сравнение последовательного и параллельного режимов на тестовом наборе. */
public class Main {
    public static List<Document> sampleDocuments(int count) {
        List<Document> docs = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            String content = i % 10 == 0 ? "" : i % 7 == 0 ? "текст #CORRUPTED" : ("слово ".repeat(i % 5 + 1));
            docs.add(new Document(String.format("D-%03d", i), content));
        }
        return docs;
    }

    public static void main(String[] args) throws InterruptedException {
        List<Document> docs = sampleDocuments(40);
        DocumentProcessor processor = new DocumentProcessor(50);
        long t0 = System.nanoTime();
        BatchResult seq = new BatchProcessor(1, processor).processSequentially(docs);
        long seqMs = (System.nanoTime() - t0) / 1_000_000;
        System.out.println("Последовательно: " + seq + ", время " + seqMs + " мс");
        for (int pool : new int[]{1, 4, 8}) {
            long t1 = System.nanoTime();
            BatchResult par = new BatchProcessor(pool, processor).processAll(docs);
            long parMs = (System.nanoTime() - t1) / 1_000_000;
            System.out.println("Пул " + pool + ": " + par + ", время " + parMs + " мс");
        }
        System.out.println("Ошибки: " + seq.getErrors());
    }
}
