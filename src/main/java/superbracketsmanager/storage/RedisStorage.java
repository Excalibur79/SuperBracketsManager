package superbracketsmanager.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RedisStorage implements Storage {

    private final JedisPool jedisPool;
    private final ObjectMapper mapper = new ObjectMapper();

    public RedisStorage(JedisPool jedisPool) {
        this.jedisPool = jedisPool;
    }

    private String key(String table, String id) {
        return "brackets:" + table + ":" + id;
    }

    @Override
    public <T> String insert(String table, T data) {
        try (Jedis jedis = jedisPool.getResource()) {
            String id = java.util.UUID.randomUUID().toString();

            try {
                Field idField = data.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(data, id);

                String json = mapper.writeValueAsString(data);
                jedis.set(key(table, id), json);

                // Add to index (list of all IDs for this table)
                jedis.sadd("brackets:index:" + table, id);
            } catch (Exception e) {
                throw new RuntimeException("Failed to insert data", e);
            }

            return id;
        }
    }

    @Override
    public <T> List<T> select(String table, Class<T> type) {
        return select(table, type, null);
    }

    @Override
    public <T> List<T> select(String table, Class<T> type, Map<String, Object> filter) {
        List<T> results = new ArrayList<>();
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> ids = jedis.smembers("brackets:index:" + table);
            for (String idStr : ids) {
                String json = jedis.get(key(table, idStr));
                if (json != null) {
                    try {
                        T obj = mapper.readValue(json, type);
                        if (matches(obj, filter)) {
                            results.add(obj);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return results;
    }

    @Override
    public <T> boolean update(String table, String id, Map<String, Object> updates) {
        try (Jedis jedis = jedisPool.getResource()) {
            String json = jedis.get(key(table, id));
            if (json == null)
                return false;

            Map<String, Object> map = mapper.readValue(json, Map.class);
            map.putAll(updates);

            jedis.set(key(table, id), mapper.writeValueAsString(map));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(String table, Map<String, Object> filter) {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> ids = jedis.smembers("brackets:index:" + table);
            boolean deletedAny = false;

            for (String id : ids) {
                String json = jedis.get(key(table, id));
                if (json != null) {
                    try {
                        Map<String, Object> map = mapper.readValue(json, Map.class);
                        if (matchesMap(map, filter)) {
                            jedis.del(key(table, id));
                            jedis.srem("brackets:index:" + table, id);
                            deletedAny = true;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            return deletedAny;
        }
    }

    private boolean matches(Object obj, Map<String, Object> filter) {
        if (filter == null || filter.isEmpty())
            return true;
        for (Map.Entry<String, Object> entry : filter.entrySet()) {
            try {
                Field field = obj.getClass().getDeclaredField(entry.getKey());
                field.setAccessible(true);
                Object value = field.get(obj);
                if ((value == null && entry.getValue() != null) || (value != null && !value.equals(entry.getValue()))) {
                    return false;
                }
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }

    private boolean matchesMap(Map<String, Object> obj, Map<String, Object> filter) {
        if (filter == null || filter.isEmpty())
            return true;
        for (Map.Entry<String, Object> entry : filter.entrySet()) {
            Object value = obj.get(entry.getKey());
            if ((value == null && entry.getValue() != null)
                    || (value != null && !value.toString().equals(entry.getValue().toString()))) {
                return false;
            }
        }
        return true;
    }
}
