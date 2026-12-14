package pr11;

import java.nio.file.Path;

/** Запуск импорта: java pr11.Main [data/clients.csv] */
public class Main {
    public static void main(String[] args) {
        ClientRepository repository = new ClientRepository();
        ClientImporter importer = new ClientImporter(new ClientCsvParser(), new ClientValidator(), repository);
        Path path = Path.of(args.length > 0 ? args[0] : "data/sample.csv");
        try {
            System.out.println(importer.importFile(path));
            System.out.println("В репозитории: " + repository.findAll().size() + " клиентов");
        } catch (ImportFailedException e) {
            System.out.println("Импорт прерван: " + e.getMessage());
        }
    }
}
