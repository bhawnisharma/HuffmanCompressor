package lab;

import java.util.Collection;
import java.util.Comparator;

/**
 * Generic class with a bounded type parameter (syllabus: generics, bounded types).
 * K must be Comparable so pairs can be ranked by key.
 */
public class Pair<K extends Comparable<K>, V> implements Comparable<Pair<K, V>> {

    private final K key;
    private final V value;

    public Pair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    public K getKey() { return key; }
    public V getValue() { return value; }

    @Override
    public int compareTo(Pair<K, V> other) {
        return key.compareTo(other.key);
    }

    @Override
    public String toString() {
        return "(" + key + ", " + value + ")";
    }

    /** Generic method with a bounded wildcard: works for List<Integer>, List<Double> ... */
    public static double sum(Collection<? extends Number> numbers) {
        double total = 0;
        for (Number n : numbers) total += n.doubleValue();
        return total;
    }

    /** Generic method with bounded type: largest element of any Comparable collection. */
    public static <T extends Comparable<? super T>> T maxOf(Collection<? extends T> items) {
        T best = null;
        for (T item : items) {
            if (best == null || item.compareTo(best) > 0) best = item;
        }
        return best;
    }

    /** Generic comparator factory (diamond operator / lambdas). */
    public static <K extends Comparable<K>, V> Comparator<Pair<K, V>> byKeyDescending() {
        return (a, b) -> b.key.compareTo(a.key);
    }
}
