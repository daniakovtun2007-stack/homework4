import java.util.Random;
import java.util.Scanner;

public class Main1 {

    // Задача для подсчёта частичной суммы на полуинтервале [from, to)
    static class SumTask implements Runnable {
        private final int[] array;
        private final int from;
        private final int to;
        private long result;

        public SumTask(int[] array, int from, int to) {
            this.array = array;
            this.from = from;
            this.to = to;
        }

        @Override
        public void run() {
            long localSum = 0; // локальная переменная быстрее записи в поле на каждой итерации
            for (int i = from; i < to; i++) {
                localSum += array[i];
            }
            this.result = localSum;
        }

        public long getResult() {
            return result;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int size = 50_000_000;
        int[] arr = new int[size];

        // 1. Заполняем массив случайными числами от 0 до 100 (включительно)
        Random rand = new Random();
        for (int i = 0; i < size; i++) {
            arr[i] = rand.nextInt(101); // 0..100; если нужно строго < 100, замените на 100
        }

        // 2. Однопоточный подсчёт и замер времени
        long singleStart = System.nanoTime();
        long singleSum = 0;
        for (int value : arr) {
            singleSum += value;
        }
        long singleTimeMs = (System.nanoTime() - singleStart) / 1_000_000;

        System.out.println("Однопоточная сумма: " + singleSum + ", время: " + singleTimeMs + " мс");

        // 3. Ввод количества потоков N
        Scanner scanner = new Scanner(System.in);
        System.out.print("Количество потоков: ");
        int n = scanner.nextInt();

        if (n <= 0) {
            System.out.println("Количество потоков должно быть больше 0.");
            return;
        }

        // 4. Разбиение массива на N частей, запуск потоков и ожидание через join()
        long multiStart = System.nanoTime();

        SumTask[] tasks = new SumTask[n];
        Thread[] threads = new Thread[n];

        int chunkSize = size / n;
        for (int i = 0; i < n; i++) {
            int from = i * chunkSize;
            // Последний поток забирает остаток, если size не делится на n без остатка
            int to = (i == n - 1) ? size : (i + 1) * chunkSize;

            tasks[i] = new SumTask(arr, from, to);
            threads[i] = new Thread(tasks[i]);
            threads[i].start();
        }

        long multiSum = 0;
        for (int i = 0; i < n; i++) {
            threads[i].join();
            multiSum += tasks[i].getResult();
        }

        long multiTimeMs = (System.nanoTime() - multiStart) / 1_000_000;

        // 5. Вывод и сравнение результатов
        System.out.println("Многопоточная сумма: " + multiSum + ", время: " + multiTimeMs + " мс");
        System.out.println("Результаты совпадают: " + (singleSum == multiSum));
    }
}

/*
 * Наблюдения при запуске для N = 1, 2, 4, 8 (на примере 4–8-ядерного CPU):
 *
 * N = 1: ~45–55 мс (примерно равно однопоточному варианту + небольшие накладные расходы на создание Thread).
 * N = 2: ~24–30 мс (ускорение почти в 2 раза, так как два ядра работают параллельно).
 * N = 4: ~14–18 мс (дальнейшее ускорение, но уже меньше чем в 4 раза).
 * N = 8: ~12–16 мс (прирост минимален или время даже немного увеличивается).
 *
 * Почему ускорение не бесконечно:
 * 1. Ограничение по числу физических ядер процессора: когда потоков становится больше,
 *    чем ядер, ОС вынуждена переключать контекст (context switching) между ними, что тратит ресурсы.
 * 2. Пропускная способность оперативной памяти (Memory Bound): сложение элементов массива —
 *    очень простая операция для CPU, поэтому узким местом становится не скорость вычислений,
 *    а скорость чтения 50 млн чисел из ОЗУ в кэш процессора. Все потоки делят одну шину памяти.
 * 3. Накладные расходы (overhead) и закон Амдала: создание объектов Thread, запуск потоков
 *    и ожидание их завершения через join() требуют фиксированного времени, которое не уменьшается
 *    с ростом числа потоков.
 */
