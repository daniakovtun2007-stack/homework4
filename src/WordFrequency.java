import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.*;

public class WordFrequency {

    public static void main(String[] args) throws IOException {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Введите путь к файлу:");
        String filePath = scanner.nextLine();

        // 1. Читаем файл
        String text = Files.readString(Path.of(filePath));

        // 2. Обрабатываем текст
        text = text.toLowerCase()
                .replaceAll("[\\p{P}\\p{N}]", " ");

        String[] words = text.trim().split("\\s+");

        // 3. Подсчитываем частоту слов
        Map<String, Integer> frequency = new HashMap<>();

        for (String word : words) {

            if (!word.isBlank()) {
                frequency.put(
                        word,
                        frequency.getOrDefault(word, 0) + 1
                );
            }
        }

        // Общее количество слов
        System.out.println("Всего слов: " + words.length);

        // Количество уникальных слов
        System.out.println("Уникальных слов: " + frequency.size());

        // 4. Топ-10 самых частых слов
        List<Map.Entry<String, Integer>> entries =
                new ArrayList<>(frequency.entrySet());

        entries.sort(new WordComparator());

        System.out.println("\nТоп-10:");

        for (int i = 0; i < Math.min(10, entries.size()); i++) {

            Map.Entry<String, Integer> entry = entries.get(i);

            System.out.println(
                    entry.getKey() + " — " + entry.getValue()
            );
        }

        // 5. Все слова в алфавитном порядке
        Map<String, Integer> sortedWords =
                new TreeMap<>(frequency);

        System.out.println("\nВсе слова:");

        sortedWords.forEach((word, count) ->
                System.out.println(word + " — " + count)
        );

        // 6. Группировка слов по первой букве
        Map<Character, List<String>> groups = new HashMap<>();

        for (String word : frequency.keySet()) {

            char firstLetter = word.charAt(0);

            groups.putIfAbsent(firstLetter, new ArrayList<>());

            groups.get(firstLetter).add(word);
        }

        // Сортируем слова внутри каждой группы
        for (List<String> group : groups.values()) {
            Collections.sort(group);
        }

        // Запрашиваем буквы
        System.out.println("\nВведите буквы для поиска:");
        String letters = scanner.nextLine().toLowerCase();

        for (char letter : letters.toCharArray()) {

            System.out.println("\nСлова на букву '" + letter + "':");

            List<String> group = groups.get(letter);

            if (group != null) {
                System.out.println(String.join(", ", group));
            } else {
                System.out.println("Таких слов нет");
            }
        }

        scanner.close();
    }

    // Компаратор для сортировки частот
    static class WordComparator
            implements Comparator<Map.Entry<String, Integer>> {

        @Override
        public int compare(
                Map.Entry<String, Integer> a,
                Map.Entry<String, Integer> b) {

            // По убыванию частоты
            int result = b.getValue().compareTo(a.getValue());

            // При равенстве — по алфавиту
            if (result == 0) {
                return a.getKey().compareTo(b.getKey());
            }

            return result;
        }
    }
}
