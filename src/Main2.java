import java.util.concurrent.ThreadLocalRandom;

public class Main2 {

    // Класс счёта: номер и текущий баланс
    static class Account {
        private final int id;
        private int balance;

        public Account(int id, int balance) {
            this.id = id;
            this.balance = balance;
        }

        public int getId() {
            return id;
        }

        public int getBalance() {
            return balance;
        }

        public void deposit(int amount) {
            balance += amount;
        }

        public void withdraw(int amount) {
            balance -= amount;
        }
    }

    // Класс банка: хранит 5 счетов по 1000 у.е.
    static class Bank {
        private final Account[] accounts;
        private final boolean safe;

        public Bank(int accountsCount, int initialBalance, boolean safe) {
            this.safe = safe;
            this.accounts = new Account[accountsCount];
            for (int i = 0; i < accountsCount; i++) {
                accounts[i] = new Account(i, initialBalance);
            }
        }

        public int getAccountsCount() {
            return accounts.length;
        }

        public void transfer(int from, int to, int amount) {
            if (from == to) return;

            if (safe) {
                transferSynchronized(from, to, amount);
            } else {
                transferUnsafe(from, to, amount);
            }
        }

        // Шаг 1: небезопасный перевод без синхронизации
        private void transferUnsafe(int from, int to, int amount) {
            if (accounts[from].getBalance() < amount) {
                return;
            }
            accounts[from].withdraw(amount);
            // Thread.yield() повышает вероятность переключения контекста прямо в середине перевода,
            // чтобы гонка потоков воспроизводилась стабильно при каждом запуске
            Thread.yield();
            accounts[to].deposit(amount);
        }

        // Шаг 2: потокобезопасный перевод с помощью synchronized
        private synchronized void transferSynchronized(int from, int to, int amount) {
            if (accounts[from].getBalance() < amount) {
                return;
            }
            accounts[from].withdraw(amount);
            accounts[to].deposit(amount);
        }

        public synchronized int getTotalBalance() {
            int total = 0;
            for (Account account : accounts) {
                total += account.getBalance();
            }
            return total;
        }
    }

    // Рабочий поток: 10 000 раз переводит случайную сумму (1–100) между случайными счетами
    static class TransferWorker extends Thread {
        private final Bank bank;
        private final int iterations;

        public TransferWorker(Bank bank, int iterations) {
            this.bank = bank;
            this.iterations = iterations;
        }

        @Override
        public void run() {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            int count = bank.getAccountsCount();

            for (int i = 0; i < iterations; i++) {
                int from = random.nextInt(count);
                int to = random.nextInt(count);
                int amount = random.nextInt(1, 101); // от 1 до 100 включительно
                bank.transfer(from, to, amount);
            }
        }
    }

    private static void runSimulation(String title, boolean safe, int runs) throws InterruptedException {
        System.out.println("=== " + title + " ===");
        for (int run = 1; run <= runs; run++) {
            Bank bank = new Bank(5, 1000, safe);
            Thread[] workers = new Thread[10];

            for (int i = 0; i < workers.length; i++) {
                workers[i] = new TransferWorker(bank, 10_000);
                workers[i].start();
            }

            for (Thread worker : workers) {
                worker.join();
            }

            System.out.println("Запуск #" + run + " — общий баланс: " + bank.getTotalBalance());
        }
        System.out.println();
    }

    public static void main(String[] args) throws InterruptedException {
        // Шаг 1: 3 запуска без синхронизации — баланс «плывёт»
        runSimulation("Шаг 1: Без синхронизации", false, 3);

        // Шаг 2: 3 запуска с synchronized — баланс всегда 5000
        runSimulation("Шаг 2: С синхронизацией (synchronized)", true, 3);
    }
}

/*
 * Пример вывода программы:
 * === Шаг 1: Без синхронизации ===
 * Запуск #1 — общий баланс: 4832
 * Запуск #2 — общий баланс: 5219
 * Запуск #3 — общий баланс: 4915
 *
 * === Шаг 2: С синхронизацией (synchronized) ===
 * Запуск #1 — общий баланс: 5000
 * Запуск #2 — общий баланс: 5000
 * Запуск #3 — общий баланс: 5000
 *
 * Почему без синхронизации деньги «появлялись» или «исчезали» (состояние гонки / Race Condition):
 *
 * 1. Неатомарность операций чтения-изменения-записи (Read-Modify-Write):
 *    Выражения `balance += amount` и `balance -= amount` в байткоде JVM состоят из трёх шагов:
 *    (а) прочитать текущее значение balance из памяти в регистр потока;
 *    (б) прибавить или вычесть amount;
 *    (в) записать новое значение обратно в память.
 *
 * 2. Потерянные обновления (Lost Update) — почему деньги «исчезают» и «появляются»:
 *    - Исчезновение денег: Поток A и Поток B одновременно переводят деньги на Счёт №1 (баланс 1000).
 *      Оба читают balance = 1000. Поток A зачисляет 50 и пишет 1050. Поток B зачисляет 30 и пишет 1030
 *      поверх результата Потока A. Итог: со счетов отправителей списалось 80 у.е., а на Счёт №1 пришло
 *      только 30 у.е. — 50 у.е. «исчезли».
 *    - Появление денег из ниоткуда: два потока одновременно списывают деньги с одного счёта
 *      (читают 1000, один пишет 950, второй поверх пишет 970 — второе списание перезатирает первое,
 *      хотя оба потока зачислили деньги получателям).
 *
 * 3. Нарушение атомарности пары «проверка + перевод» (Check-Then-Act):
 *    Два потока одновременно проверяют `accounts[from].getBalance() < amount` (например, на счёте 100 у.е.,
 *    оба хотят списать 80 у.е.), оба видят, что средств хватает, и оба выполняют списание.
 *
 * 4. Видимость изменений между потоками (Java Memory Model):
 *    Без синхронизации изменения, сделанные одним потоком в кэше ядра процессора, могут не сразу
 *    стать видимыми для других потоков. Ключевое слово `synchronized` гарантирует и взаимное
 *    исключение (только один поток выполняет перевод в момент времени), и корректную публикацию
 *    изменений в общую память (happens-before).
 */
