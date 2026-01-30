package superbracketsmanager.storage;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import java.util.stream.Collectors;

public class InMemoryStorage implements Storage {

    private final Map<String, Map<String, Object>> data = new ConcurrentHashMap<>();

    @Override
    public <T> String insert(String table, T object) {
        data.putIfAbsent(table, new ConcurrentHashMap<>());

        String id = UUID.randomUUID().toString();

        try {
            Field idField = object.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(object, id);
        } catch (Exception e) {
            throw new RuntimeException("Object must have an 'id' field", e);
        }

        data.get(table).put(id, object);
        return id;
    }

    @Override
    public <T> List<T> select(String table, Class<T> type) {
        if (!data.containsKey(table))
            return Collections.emptyList();
        return data.get(table).values().stream()
                .map(type::cast)
                .collect(Collectors.toList());
    }

    @Override
    public <T> List<T> select(String table, Class<T> type, Map<String, Object> filter) {
        if (!data.containsKey(table))
            return Collections.emptyList();

        return data.get(table).values().stream()
                .filter(obj -> matches(obj, filter))
                .map(type::cast)
                .collect(Collectors.toList());
    }

    @Override
    public <T> boolean update(String table, String id, Map<String, Object> updates) {
        if (!data.containsKey(table) || !data.get(table).containsKey(id))
            return false;

        Object obj = data.get(table).get(id);
        updates.forEach((k, v) -> {
            try {
                Field field = obj.getClass().getDeclaredField(k);
                field.setAccessible(true);
                field.set(obj, v);
            } catch (NoSuchFieldException e) {
                // Ignore unknown fields or handle gracefully
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        });
        return true;
    }

    @Override
    public boolean delete(String table, Map<String, Object> filter) {
        if (!data.containsKey(table))
            return false;

        List<String> idsToDelete = data.get(table).entrySet().stream()
                .filter(entry -> matches(entry.getValue(), filter))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        idsToDelete.forEach(data.get(table)::remove);
        return !idsToDelete.isEmpty();
    }

    private boolean matches(Object obj, Map<String, Object> filter) {
        if (filter == null || filter.isEmpty())
            return true;

        for (Map.Entry<String, Object> entry : filter.entrySet()) {
            try {
                Field field = obj.getClass().getDeclaredField(entry.getKey());
                field.setAccessible(true);
                Object value = field.get(obj);
                if (!Objects.equals(value, entry.getValue())) {
                    return false;
                }
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }
}
