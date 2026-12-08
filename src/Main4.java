import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

class Task {
    private String title;
    private int priority; // 1 — высокий ... 5 — низкий
    private boolean done;

    public Task(String title, int priority) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название задачи не может быть пустым");
        }
        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException("Приоритет должен быть от 1 до 5");
        }
        this.title = title.trim();
        this.priority = priority;
        this.done = false;
    }

    public String getTitle() {
        return title;
    }

    public int getPriority() {
        return priority;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    @Override
    public String toString() {
        String status = done ? "[x]" : "[ ]";
        return status + " " + title + " (приоритет " + priority + ")";
    }
}

class TaskPriorityComparator implements Comparator<Task> {
    @Override
    public int compare(Task first, Task second) {
        int byPriority = Integer.compare(first.getPriority(), second.getPriority());
        if (byPriority != 0) {
            return byPriority;
        }
        return first.getTitle().compareToIgnoreCase(second.getTitle());
    }
}

class TodoList {
    private List<Task> tasks = new ArrayList<>();

    public void add(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Задача не может быть null");
        }
        tasks.add(task);
    }

    public void remove(int index) {
        validateIndex(index);
        tasks.remove(index);
    }

    public void markDone(int index) {
        validateIndex(index);
        tasks.get(index).setDone(true);
    }

    public List<Task> getActive() {
        List<Task> activeTasks = new ArrayList<>();
        for (Task task : tasks) {
            if (!task.isDone()) {
                activeTasks.add(task);
            }
        }
        return activeTasks;
    }

    public void sortByPriority() {
        Collections.sort(tasks, new TaskPriorityComparator());
    }

    public int removeCompleted() {
        int removedCount = 0;
        Iterator<Task> iterator = tasks.iterator();

        // Удалять элементы коллекции во время обхода через стандартный цикл for-each нельзя:
        // for-each под капотом использует Iterator, а вызов list.remove(...) напрямую
        // изменяет счётчик модификаций списка (modCount) в обход итератора.
        // При следующем обращении итератора он обнаруживает несоответствие modCount
        // и выбрасывает ConcurrentModificationException. Метод iterator.remove()
        // безопасно удаляет текущий элемент и синхронизирует состояние итератора.
        while (iterator.hasNext()) {
            Task task = iterator.next();
            if (task.isDone()) {
                iterator.remove();
                removedCount++;
            }
        }

        return removedCount;
    }

    public List<Task> getAll() {
        return Collections.unmodifiableList(tasks);
    }

    public int size() {
        return tasks.size();
    }

    private void validateIndex(int index) {
        if (index < 0 || index >= tasks.size()) {
            throw new IndexOutOfBoundsException(
                    "Некорректный индекс задачи: " + index + " (доступно: 0.." + (tasks.size() - 1) + ")"
            );
        }
    }
}

public class Main4 {
    public static void main(String[] args) {
        TodoList todoList = new TodoList();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMenu();
            System.out.print("Выберите пункт: ");
            String choiceLine = scanner.nextLine().trim();

            int choice;
            try {
                choice = Integer.parseInt(choiceLine);
            } catch (NumberFormatException e) {
                System.out.println("Введите номер пункта меню (цифру).");
                continue;
            }

            switch (choice) {
                case 1 -> handleAdd(scanner, todoList);
                case 2 -> printNumberedTasks(todoList.getAll());
                case 3 -> handleMarkDone(scanner, todoList);
                case 4 -> printNumberedTasks(todoList.getActive());
                case 5 -> {
                    int removed = todoList.removeCompleted();
                    System.out.println("Удалено выполненных задач: " + removed);
                }
                case 0 -> {
                    System.out.println("Выход из программы.");
                    scanner.close();
                    return;
                }
                default -> System.out.println("Неизвестный пункт меню.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- МЕНЮ ---");
        System.out.println("1 — добавить");
        System.out.println("2 — показать все");
        System.out.println("3 — отметить выполненной");
        System.out.println("4 — показать активные");
        System.out.println("5 — удалить выполненные");
        System.out.println("0 — выход");
    }

    private static void handleAdd(Scanner scanner, TodoList todoList) {
        System.out.print("Введите название задачи: ");
        String title = scanner.nextLine();

        System.out.print("Введите приоритет (1 — высокий ... 5 — низкий): ");
        String priorityLine = scanner.nextLine().trim();

        try {
            int priority = Integer.parseInt(priorityLine);
            todoList.add(new Task(title, priority));
            System.out.println("Задача добавлена.");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: приоритет должен быть целым числом от 1 до 5.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private static void handleMarkDone(Scanner scanner, TodoList todoList) {
        if (todoList.size() == 0) {
            System.out.println("Список задач пуст.");
            return;
        }
        printNumberedTasks(todoList.getAll());
        System.out.print("Введите номер задачи для отметки выполнения: ");
        String numberLine = scanner.nextLine().trim();

        try {
            int taskNumber = Integer.parseInt(numberLine);
            // Пользователь видит нумерацию с 1, а внутри списка индекс начинается с 0
            todoList.markDone(taskNumber - 1);
            System.out.println("Задача отмечена как выполненная.");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число.");
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Ошибка: задачи с таким номером не существует.");
        }
    }

    private static void printNumberedTasks(List<Task> list) {
        if (list.isEmpty()) {
            System.out.println("Список пуст.");
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            System.out.println((i + 1) + ". " + list.get(i));
        }
    }
}