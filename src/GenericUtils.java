import java.util.Collections;
import java.util.List;

public final class GenericUtils {

    private GenericUtils() {
    }

    public static <T extends Comparable<T>> T max(List<T> list) {
        if (list == null || list.isEmpty()) {
            throw new IllegalArgumentException("Список не должен быть пустым.");
        }

        T currentMax = list.get(0);
        for (int i = 1; i < list.size(); i++) {
            T item = list.get(i);
            if (item.compareTo(currentMax) > 0) {
                currentMax = item;
            }
        }
        return currentMax;
    }

    public static double sum(List<? extends Number> numbers) {
        if (numbers == null) {
            throw new IllegalArgumentException("Список чисел не должен быть null.");
        }

        double total = 0.0;
        for (Number number : numbers) {
            if (number != null) {
                total += number.doubleValue();
            }
        }
        return total;
    }

    public static <T> void swap(List<T> list, int i, int j) {
        if (list == null) {
            throw new IllegalArgumentException("Список не должен быть null.");
        }
        if (i < 0 || i >= list.size() || j < 0 || j >= list.size()) {
            throw new IndexOutOfBoundsException(
                    "Некорректные индексы: i=" + i + ", j=" + j + ", размер списка=" + list.size()
            );
        }
        if (i != j) {
            Collections.swap(list, i, j);
        }
    }
}