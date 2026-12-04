import java.io.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

public class GradesReportApp {

    private static final int MAX_STUDENTS = 100;
    private static final String INPUT_FILE = "grades.txt";
    private static final String OUTPUT_FILE = "report.txt";

    public static void main(String[] args) {
        Student[] students = new Student[MAX_STUDENTS];
        int studentCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(INPUT_FILE))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();

                if (trimmed.isEmpty()) {
                    System.out.printf("Строка %d пропущена: \"%s\"%n", lineNumber, line);
                    continue;
                }

                Student parsed = parseStudentLine(trimmed);
                if (parsed == null) {
                    System.out.printf("Строка %d пропущена: \"%s\"%n", lineNumber, line);
                    continue;
                }

                if (studentCount >= MAX_STUDENTS) {
                    System.out.printf("Предупреждение: достигнут лимит в %d студентов. Строка %d пропущена: \"%s\"%n",
                            MAX_STUDENTS, lineNumber, line);
                    continue;
                }

                students[studentCount++] = parsed;
            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла " + INPUT_FILE + ": " + e.getMessage());
            return;
        }

        if (studentCount == 0) {
            System.out.println("Нет корректных данных о студентах для формирования отчёта.");
            return;
        }

        Student[] validStudents = Arrays.copyOf(students, studentCount);
        Arrays.sort(validStudents, Comparator.comparingDouble(Student::getAverage).reversed());

        double groupAverage = calculateGroupAverage(validStudents);
        Student bestStudent = validStudents[0];

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(OUTPUT_FILE))) {
            for (Student student : validStudents) {
                writer.write(String.format(Locale.US, "%-11s %.2f", student.getLastName(), student.getAverage()));
                writer.newLine();
            }

            writer.write(String.format(Locale.US, "Лучший студент: %s (%.2f)",
                    bestStudent.getLastName(), bestStudent.getAverage()));
            writer.newLine();

            writer.write(String.format(Locale.US, "Средний балл группы: %.2f", groupAverage));
            writer.newLine();

            System.out.println("Отчёт успешно сохранён в " + OUTPUT_FILE);
        } catch (IOException e) {
            System.out.println("Ошибка записи отчёта в файл " + OUTPUT_FILE + ": " + e.getMessage());
        }
    }

    private static Student parseStudentLine(String line) {
        String[] parts = line.split(";");
        if (parts.length < 2) {
            return null;
        }

        String lastName = parts[0].trim();
        if (lastName.isEmpty()) {
            return null;
        }

        int[] grades = new int[parts.length - 1];
        for (int i = 1; i < parts.length; i++) {
            String rawGrade = parts[i].trim();
            if (rawGrade.isEmpty()) {
                return null;
            }
            try {
                grades[i - 1] = Integer.parseInt(rawGrade);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        return new Student(lastName, grades);
    }

    private static double calculateGroupAverage(Student[] students) {
        double sum = 0.0;
        for (Student student : students) {
            sum += student.getAverage();
        }
        return sum / students.length;
    }
}