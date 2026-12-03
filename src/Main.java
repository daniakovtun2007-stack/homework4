public class Main {

    public static void main(String[] args) {


        System.out.println("=== MONEY ===");

        Money money1 = new Money(10000, "UAH");
        Money money2 = new Money(2550, "UAH");

        Money result = money1.add(money2);

        System.out.println(
                money1 + " + " + money2 + " = " + result
        );

        System.out.println(
                "Исходный объект не изменился: " + money1
        );


        Money dollars = new Money(5000, "USD");

        try {

            money1.add(dollars);

        } catch (IllegalArgumentException e) {

            System.out.println("Ошибка: " + e.getMessage());
        }


        Money subtraction = money1.subtract(money2);

        System.out.println("Вычитание: " + subtraction);


        Money multiplication = money1.multiply(3);

        System.out.println("Умножение: " + multiplication);



        System.out.println("\n=== ROUTE ===");

        String[] cities = {
                "Киев",
                "Житомир",
                "Ровно",
                "Львов"
        };

        Route route = new Route(cities);

        System.out.println("Маршрут: " + route);


        cities[0] = "Одесса";

        System.out.println(
                "После изменения исходного массива: " + route
        );


        String[] copiedCities = route.getStops();


        copiedCities[1] = "Харьков";

        System.out.println(
                "После попытки изменить: " + route
        );


        System.out.println("\n=== STRING VS STRINGBUILDER ===");

        int iterations = 10_000;


        long startString = System.currentTimeMillis();

        String text = "";

        for (int i = 0; i < iterations; i++) {

            text += i;
        }

        long endString = System.currentTimeMillis();

        long stringTime = endString - startString;


        long startBuilder = System.currentTimeMillis();

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < iterations; i++) {

            builder.append(i);
        }

        String resultString = builder.toString();

        long endBuilder = System.currentTimeMillis();

        long builderTime = endBuilder - startBuilder;


        System.out.println("String: " + stringTime + " ms");

        System.out.println("StringBuilder: " + builderTime + " ms");

        System.out.println("String length: " + text.length());

        System.out.println("Builder length: " + resultString.length());


    }
}