
public class CustomHashMap<K, V> {
    private static class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private static final int DEFAULT_CAPACITY = 32;
    private static final double LOAD_FACTOR = 0.75;

    private Entry<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public CustomHashMap() {
        this.buckets = (Entry<K, V>[]) new Entry[DEFAULT_CAPACITY];
        this.size = 0;
    }

    private int getBucketIndex(K key, int capacity) {
        if (key == null) {
            return 0;
        }
        int hash = key.hashCode();
        // Bitwise mask agar indeks selalu non-negatif sebelum modulo
        return (hash & 0x7fffffff) % capacity;
    }

    public void put(K key, V value) {
        if ((double) (size + 1) / buckets.length > LOAD_FACTOR) {
            resize();
        }
        int idx = getBucketIndex(key, buckets.length);
        Entry<K, V> current = buckets[idx];
        while (current != null) {
            if (key == null ? current.key == null : key.equals(current.key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }
        Entry<K, V> newEntry = new Entry<K, V>(key, value);
        newEntry.next = buckets[idx];
        buckets[idx] = newEntry;
        size++;
    }

    public V get(K key) {
        int idx = getBucketIndex(key, buckets.length);
        Entry<K, V> current = buckets[idx];
        while (current != null) {
            if (key == null ? current.key == null : key.equals(current.key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        int idx = getBucketIndex(key, buckets.length);
        Entry<K, V> current = buckets[idx];
        while (current != null) {
            if (key == null ? current.key == null : key.equals(current.key)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public CustomArrayList<K> keys() {
        CustomArrayList<K> result = new CustomArrayList<K>(size);
        for (int i = 0; i < buckets.length; i++) {
            Entry<K, V> current = buckets[i];
            while (current != null) {
                result.add(current.key);
                current = current.next;
            }
        }
        return result;
    }

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        int newCapacity = buckets.length * 2;
        Entry<K, V>[] newBuckets = (Entry<K, V>[]) new Entry[newCapacity];
        for (int i = 0; i < buckets.length; i++) {
            Entry<K, V> current = buckets[i];
            while (current != null) {
                Entry<K, V> next = current.next;
                int newIdx = getBucketIndex(current.key, newCapacity);
                current.next = newBuckets[newIdx];
                newBuckets[newIdx] = current;
                current = next;
            }
        }
        buckets = newBuckets;
    }
}
