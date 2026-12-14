package pr16;

import java.util.List;

/** Самопроверка параллельной обработки. */
public class SelfCheck {
    private static int passed, failed;

    public static void main(String[] args) throws InterruptedException {
        DocumentProcessor p = new DocumentProcessor(5);
        List<Document> docs = Main.sampleDocuments(40);
        BatchResult seq = new BatchProcessor(1, p).processSequentially(docs);
        for (int pool : new int[]{1, 4, 8}) {
            BatchResult par = new BatchProcessor(pool, p).processAll(docs);
            report("пул " + pool + " даёт тот же результат, что и последовательный режим",
                    par.getSuccessCount() == seq.getSuccessCount() && par.getErrors().equals(seq.getErrors())
                            && par.getTotalWords() == seq.getTotalWords(), par.toString());
        }
        boolean stable = true;
        for (int run = 0; run < 20; run++) {
            BatchResult r = new BatchProcessor(8, new DocumentProcessor(0)).processAll(Main.sampleDocuments(200));
            stable &= r.getSuccessCount() == 154 && r.getErrorCount() == 46;
        }
        report("20 повторов на 200 документах: счётчики детерминированы", stable, "успешно 154, ошибок 46 в каждом запуске");
        BatchResult errs = new BatchProcessor(4, p).processAll(List.of(new Document("A", "ok"), new Document("B", ""), new Document("C", "x #CORRUPTED"), new Document("D", "a b c")));
        report("ошибка одного документа не отменяет остальные", errs.getSuccessCount() == 2 && errs.getErrorCount() == 2, errs + " " + errs.getErrors());
        BatchResult empty = new BatchProcessor(2, p).processAll(List.of());
        report("пустой список документов", empty.getSuccessCount() == 0 && empty.getErrorCount() == 0, empty.toString());
        error("размер пула 0", () -> new BatchProcessor(0, p));
        report("размер пула 1 (нижняя граница)", new BatchProcessor(1, p) != null, "создан");
        report("размер пула 8 (обязательная верхняя граница)", new BatchProcessor(8, p) != null, "создан");
        error("размер пула 9", () -> new BatchProcessor(9, p));
        int before = Thread.activeCount();
        new BatchProcessor(8, p).processAll(docs);
        Thread.sleep(100);
        report("после processAll потоки пула завершены (shutdown)", Thread.activeCount() <= before, "активных потоков: " + Thread.activeCount());
        System.out.println("\nИтог SelfCheck: пройдено " + passed + ", ошибок " + failed);
        if (failed > 0) System.exit(1);
    }

    private static void error(String n, Runnable r) {
        try { r.run(); report(n, false, "нет исключения"); } catch (IllegalArgumentException e) { report(n, true, e.getMessage()); }
    }
    private static void report(String n, boolean ok, String info) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "[OK]   " : "[FAIL] ") + n + " -> " + info);
    }
}
