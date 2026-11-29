package learning._020_static_keyword_in_depth.assignment;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ASSIGNMENT 5 - Static Nested Class
 * Implement Entry<K,V> as a static nested class and Cache<K,V> as a static nested cache.
 * Cache should support put, get, size, and clear.
 */
public final class Assignment05_StaticNestedCache {
    private Assignment05_StaticNestedCache() { }

    public static final class Entry<K, V> {
        private final K key;
        private final V value;

        public Entry(K key, V value) {
            throw new UnsupportedOperationException("TODO");
        }

        public K getKey() { throw new UnsupportedOperationException("TODO"); }
        public V getValue() { throw new UnsupportedOperationException("TODO"); }
    }

    public static final class Cache<K, V> {
        private final Map<K, V> values = new LinkedHashMap<>();

        public void put(K key, V value) { throw new UnsupportedOperationException("TODO"); }
        public V get(K key) { throw new UnsupportedOperationException("TODO"); }
        public int size() { throw new UnsupportedOperationException("TODO"); }
        public void clear() { throw new UnsupportedOperationException("TODO"); }
    }

    public static void main(String[] args) {
        Cache<String, Integer> cache = new Cache<>();
        cache.put("java", 20);
        System.out.println(cache.get("java"));
    }
}

