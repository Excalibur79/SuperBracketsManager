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

    private String key(String table, int id) {
        return "brackets:" + table + ":" + id;
    }

    private String idKey(String table) {
        return "brackets:ids:" + table;
    }

    @Override
    public <T> int insert(String table, T data) {
        try (Jedis jedis = jedisPool.getResource()) {
            long id = jedis.incr(idKey(table));

            try {
                Field idField = data.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(data, (int) id);

                String json = mapper.writeValueAsString(data);
                jedis.set(key(table, (int) id), json);

                // Add to index (list of all IDs for this table)
                jedis.sadd("brackets:index:" + table, String.valueOf(id));
            } catch (Exception e) {
                throw new RuntimeException("Failed to insert data", e);
            }

            return (int) id;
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
                String json = jedis.get(key(table, Integer.parseInt(idStr)));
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
    public <T> boolean update(String table, int id, Map<String, Object> updates) {
        try (Jedis jedis = jedisPool.getResource()) {
            String json = jedis.get(key(table, id));
            if (json == null)
                return false;

            Map<String, Object> map = mapper.readValue(json, Map.class);
            map.putAll(updates);

            // Re-serialize with specific type is tricky without the class,
            // but we can just save the map as JSON if we are careful,
            // OR we should really load as object and update fields.
            // Simplified approach: Load as Map, update Map, Save Map.
            // Warning: specialized types might be lost if not careful, but for POJOs
            // usually ok.

            // Better approach: We know the structure from the stored JSON.
            // Ideally update takes the class, but the interface doesn't enforce it.
            // For now, updating the JSON map is safe enough for basic fields.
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

            for (String idStr : ids) {
                int id = Integer.parseInt(idStr);
                String json = jedis.get(key(table, id));
                if (json != null) {
                    try {
                        Map<String, Object> map = mapper.readValue(json, Map.class);
                        if (matchesMap(map, filter)) {
                            jedis.del(key(table, id));
                            jedis.srem("brackets:index:" + table, idStr);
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
            // Simple equality check, handling some type conversions might be needed (e.g.
            // Integer vs Long)
            if ((value == null && entry.getValue() != null)
                    || (value != null && !value.toString().equals(entry.getValue().toString()))) {
                return false;
            }
        }
        return true;
    }
}
