import java.util.Arrays;
import java.util.Objects;

class Book implements Cloneable {
    private String isbn;
    private String title;
    private String author;
    private int year;

    public Book(String isbn, String title, String author, int year) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.year = year;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    @Override
    public String toString() {
        return String.format("«%s» (%s, %d, ISBN: %s)", title, author, year, isbn);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Book book = (Book) o;
        return Objects.equals(isbn, book.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(isbn);
    }

    @Override
    public Book clone() {
        try {
            return (Book) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Клонирование Book должно поддерживаться", e);
        }
    }
}

class Library implements Cloneable {
    private String name;
    private Book[] books;
    private int size;

    public Library(String name, int capacity) {
        this.name = name;
        this.books = new Book[Math.max(0, capacity)];
        this.size = 0;
    }

    public boolean contains(Book book) {
        if (book == null) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            if (Objects.equals(books[i], book)) {
                return true;
            }
        }
        return false;
    }

    public boolean addBook(Book book) {
        if (book == null) {
            return false;
        }
        if (contains(book)) {
            System.out.println("Книга «" + book.getTitle() + "» уже есть в библиотеке");
            return false;
        }
        if (size == books.length) {
            int newCapacity = books.length == 0 ? 4 : books.length * 2;
            books = Arrays.copyOf(books, newCapacity);
        }
        books[size++] = book;
        return true;
    }

    public Book getBook(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Некорректный индекс книги: " + index);
        }
        return books[index];
    }

    @Override
    public String toString() {
        return "Library{name='" + name + "', books=" + size + "}";
    }

    @Override
    public Library clone() {
        try {
            Library copy = (Library) super.clone();
            copy.books = new Book[this.books.length];
            for (int i = 0; i < this.size; i++) {
                copy.books[i] = this.books[i].clone();
            }
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Клонирование Library должно поддерживаться", e);
        }
    }
}

public class Main3 {
    public static void main(String[] args) {
        Book b1 = new Book("978-5-4461-0468-0", "Чистый код", "Роберт Мартин", 2008);
        Book b2 = new Book("978-5-4461-0468-0", "Чистый код (другое издание)", "Роберт Мартин", 2019);

        System.out.println("b1 == b2: " + (b1 == b2));
        System.out.println("b1.equals(b2): " + b1.equals(b2));
        System.out.println("hashCode совпадает: " + (b1.hashCode() == b2.hashCode()));

        Library original = new Library("Городская", 5);
        original.addBook(b1);
        original.addBook(new Book("978-5-496-00001-0", "Совершенный код", "Стив Макконнелл", 2004));
        original.addBook(new Book("978-5-4461-1234-0", "Философия Java", "Брюс Эккель", 2015));

        // Попытка добавить дубликат по ISBN (b2 имеет тот же ISBN, что и b1)
        original.addBook(b2);

        System.out.println("Оригинал: " + original);

        Library clonedLibrary = original.clone();
        Book clonedCleanCode = clonedLibrary.getBook(0);
        clonedCleanCode.setTitle("Чистый код (2-е изд.)");

        System.out.println("Копия после изменения названия книги: «" + clonedCleanCode.getTitle() + "»");
        System.out.println("Оригинал не изменился: «" + original.getBook(0).getTitle() + "»");
    }
}