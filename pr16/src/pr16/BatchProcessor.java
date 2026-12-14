package pr16;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Параллельная обработка документов ограниченным пулом потоков.
 * Автор: Бараев Роман Олегович, группа ЭФБО-04-25.
 * Вариант 7: параметр 40 ограничивается обязательным пределом 8 потоков.
 */
public class BatchProcessor {
    static final int MIN_POOL_SIZE = 1;
    /** Вариант 7: запрошенный предел; обязательная граница 8 имеет приоритет. */
    static final int VARIANT_POOL_LIMIT = 40;
    static final int MAX_POOL_SIZE = Math.min(VARIANT_POOL_LIMIT, 8);

    private final int poolSize;
    private final DocumentProcessor processor;

    public BatchProcessor(int poolSize, DocumentProcessor processor) {
        if (poolSize < MIN_POOL_SIZE || poolSize > MAX_POOL_SIZE) {
            throw new IllegalArgumentException("размер пула должен быть от " + MIN_POOL_SIZE + " до " + MAX_POOL_SIZE + ", получено " + poolSize);
        }
        this.poolSize = poolSize;
        this.processor = processor;
    }

    public BatchResult processAll(List<Document> documents) throws InterruptedException {
        BatchResult result = new BatchResult();
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        try {
            List<Future<ProcessingResult>> futures = new ArrayList<>();
            List<String> ids = new ArrayList<>();
            for (Document d : documents) {
                Callable<ProcessingResult> task = () -> processor.process(d);   // одна задача на документ
                futures.add(executor.submit(task));
                ids.add(d.id());
            }
            for (int i = 0; i < futures.size(); i++) {
                try {
                    result.registerSuccess(futures.get(i).get());
                } catch (ExecutionException e) {                              // ошибка только этого документа
                    result.registerError(ids.get(i), e.getCause().getMessage());
                }
            }
        } finally {
            executor.shutdown();                                             // гарантированное закрытие пула
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        }
        return result;
    }

    /** Последовательная версия — для сравнения времени и результатов. */
    public BatchResult processSequentially(List<Document> documents) throws InterruptedException {
        BatchResult result = new BatchResult();
        for (Document d : documents) {
            try {
                result.registerSuccess(processor.process(d));
            } catch (IllegalArgumentException | IllegalStateException e) {
                result.registerError(d.id(), e.getMessage());
            }
        }
        return result;
    }
}
