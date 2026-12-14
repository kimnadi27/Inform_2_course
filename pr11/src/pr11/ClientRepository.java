package pr11;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Хранилище клиентов в памяти с уникальным ключом ИНН. */
public class ClientRepository {
    private final Map<String, Client> byInn = new LinkedHashMap<>();

    public void save(Client client) {
        if (byInn.putIfAbsent(client.inn(), client) != null) {
            throw new IllegalStateException("клиент с ИНН " + client.inn() + " уже существует");
        }
    }

    public Optional<Client> findByInn(String inn) { return Optional.ofNullable(byInn.get(inn)); }
    public List<Client> findAll() { return new ArrayList<>(byInn.values()); }
}
