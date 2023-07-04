package backend.model;

/**
 * Store the coordinates of a point.
 * 
 * @param x The x coordinate.
 * @param y The y coordinate.
 */
public record Point(double x, double y) {
    public Point add(Point other) {
        return new Point(x() + other.x(), y() + other.y());
    }

    public Point diff(Point other) {
        return new Point(x() - other.x(), y() - other.y());
    }

    @Override
    public String toString() {
        return String.format("{%.2f , %.2f}", x(), y());
    }
}
