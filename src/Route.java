import java.util.Arrays;

public final class Route {

    private final String[] stops;

    public Route(String[] stops) {

        if (stops == null) {
            throw new IllegalArgumentException("Stops cannot be null");
        }

        this.stops = Arrays.copyOf(stops, stops.length);
    }

    public String[] getStops() {

        return Arrays.copyOf(stops, stops.length);
    }

    @Override
    public String toString() {
        return Arrays.toString(stops);
    }
}