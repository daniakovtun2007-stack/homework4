import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main5 {

    public static boolean isBalanced(String text) {
        Stack<Character> stack = new Stack<>();

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch == '(' || ch == '[' || ch == '{') {
                stack.push(ch);
            } else if (ch == ')' || ch == ']' || ch == '}') {
                if (stack.isEmpty()) {
                    return false;
                }
                char top = stack.pop();
                if (!isMatchingPair(top, ch)) {
                    return false;
                }
            }
        }

        return stack.isEmpty();
    }

    private static boolean isMatchingPair(char open, char close) {
        return (open == '(' && close == ')')
                || (open == '[' && close == ']')
                || (open == '{' && close == '}');
    }

    public static void main(String[] args) {
        // 1. Демонстрация Pair и swap()
        Pair<String, Integer> cityPopulation = new Pair<>("Киев", 2884000);
        Pair<Integer, String> swappedPair = cityPopulation.swap();
        System.out.println("Pair: " + cityPopulation + " -> " + swappedPair);

        // 2. Демонстрация max и swap для Integer
        List<Integer> integers = new ArrayList<>(Arrays.asList(3, 17, 5));
        System.out.println("max(" + integers + ") = " + GenericUtils.max(integers));
        GenericUtils.swap(integers, 0, 2);
        System.out.println("swap(0, 2) на Integer: " + integers);

        // 3. Демонстрация max и swap для String
        List<String> fruits = new ArrayList<>(Arrays.asList("груша", "яблоко", "апельсин"));
        System.out.println("max(" + fruits + ") = " + GenericUtils.max(fruits));
        GenericUtils.swap(fruits, 0, 1);
        System.out.println("swap(0, 1) на String: " + fruits);

        // 4. Демонстрация sum и swap для Double (и смешанных Number)
        List<Double> doubles = new ArrayList<>(Arrays.asList(1.5, 2.5, 3.0));
        System.out.println("sum(" + doubles + ") = " + GenericUtils.sum(doubles));
        GenericUtils.swap(doubles, 0, 2);
        System.out.println("swap(0, 2) на Double: " + doubles);

        List<Number> mixedNumbers = Arrays.asList(1, 2.5, 3);
        System.out.println("sum(" + mixedNumbers + ") = " + GenericUtils.sum(mixedNumbers));

        // 5. Проверка расстановки скобок с вводом с клавиатуры
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите строку для проверки скобок: ");
        if (scanner.hasNextLine()) {
            String input = scanner.nextLine();
            if (isBalanced(input)) {
                System.out.println("\"" + input + "\" — скобки расставлены верно");
            } else {
                System.out.println("\"" + input + "\" — ошибка в расстановке скобок");
            }
        }
    }
}