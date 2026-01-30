package superbracketsmanager.storage;

import java.util.List;
import java.util.Map;

public interface Storage {
    <T> String insert(String table, T data);

    <T> List<T> select(String table, Class<T> type);

    <T> List<T> select(String table, Class<T> type, Map<String, Object> filter);

    <T> boolean update(String table, String id, Map<String, Object> data);

    boolean delete(String table, Map<String, Object> filter);
}
