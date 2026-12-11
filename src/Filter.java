@FunctionalInterface
public interface Filter<T> {
    boolean accept(T value);
}