import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

class Student {
    private final String lastName;
    private final int[] grades;

    public Student(String lastName, int[] grades) {
        this.lastName = lastName;
        this.grades = grades;
    }

    public String getLastName() {
        return lastName;
    }

    public int[] getGrades() {
        return grades;
    }

    public double getAverage() {
        if (grades == null || grades.length == 0) {
            return 0.0;
        }
        int sum = 0;
        for (int grade : grades) {
            sum += grade;
        }
        return (double) sum / grades.length;
    }
}