public class Main6 {
    public static void main(String[] args) {
        MyLinkedList<Integer> list = new MyLinkedList<>();
        list.addLast(3);
        list.addLast(8);
        list.addLast(15);
        list.addLast(4);
        list.addLast(42);
        list.addLast(7);

        System.out.print("Список:");
        for (Integer value : list) {
            System.out.print(" " + value);
        }
        System.out.println();

        System.out.println("Размер: " + list.size() + ", первый: " + list.get(0));

        MyLinkedList<Integer> evenNumbers = list.filter(new Filter<Integer>() {
            @Override
            public boolean accept(Integer value) {
                return value % 2 == 0;
            }
        });

        System.out.print("Чётные (анонимный фильтр):");
        for (Integer value : evenNumbers) {
            System.out.print(" " + value);
        }
        System.out.println();

        System.out.println("Статистика (локальный класс): " + list.printStatistics());
    }
}