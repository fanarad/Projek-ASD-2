
public class CustomHashSet<T> {
    private static final Object PRESENT = new Object();
    private final CustomHashMap<T, Object> map;

    public CustomHashSet() {
        this.map = new CustomHashMap<T, Object>();
    }

    public void add(T item) {
        map.put(item, PRESENT);
    }

    public boolean contains(T item) {
        return map.containsKey(item);
    }

    public int size() {
        return map.size();
    }

    public CustomArrayList<T> toList() {
        return map.keys();
    }
}
