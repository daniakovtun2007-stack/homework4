import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<T> implements Iterable<T> {

    private Node<T> head;
    private int size;

    private static class Node<T> {
        T value;
        Node<T> next;

        Node(T value, Node<T> next) {
            this.value = value;
            this.next = next;
        }
    }


    private class MyIterator implements Iterator<T> {
        private Node<T> current = head;

        @Override
        public boolean hasNext() {
            return current != null;
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            T val = current.value;
            current = current.next;
            return val;
        }
    }

    public void addFirst(T value) {
        head = new Node<>(value, head);
        size++;
    }

    public void addLast(T value) {
        Node<T> newNode = new Node<>(value, null);
        if (head == null) {
            head = newNode;
        } else {
            Node<T> current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
        size++;
    }

    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.value;
    }

    public int size() {
        return size;
    }

    public T removeFirst() {
        if (head == null) {
            throw new NoSuchElementException("List is empty");
        }
        T removed = head.value;
        head = head.next;
        size--;
        return removed;
    }

    @Override
    public Iterator<T> iterator() {
        return new MyIterator();
    }

    public MyLinkedList<T> filter(Filter<T> f) {
        MyLinkedList<T> result = new MyLinkedList<>();
        for (T item : this) {
            if (f.accept(item)) {
                result.addLast(item);
            }
        }
        return result;
    }

    public String printStatistics() {

        class StatsCounter {
            int countElements() {
                int count = 0;
                Node<T> current = head;
                while (current != null) {
                    count++;
                    current = current.next;
                }
                return count;
            }

            String format() {
                return "элементов " + countElements();
            }
        }

        StatsCounter counter = new StatsCounter();
        return counter.format();
    }
}