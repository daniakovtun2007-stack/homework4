import java.util.LinkedList;

public class Stack<T> {
    private final LinkedList<T> elements = new LinkedList<>();

    public void push(T item) {
        elements.addFirst(item);
    }

    public T pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Невозможно выполнить pop: стек пуст.");
        }
        return elements.removeFirst();
    }

    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Невозможно выполнить peek: стек пуст.");
        }
        return elements.peekFirst();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    public int size() {
        return elements.size();
    }
}