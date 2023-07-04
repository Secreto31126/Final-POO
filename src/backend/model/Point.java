package backend.model;

/**
 * Store the coordinates of a point.
 * 
 * @apiNote Maybe a record isn't the most appropriate, since the figures must be
 *          able to move. Although, it might not be necesary since `diff()`
 *          already returns a new instance of Point.
 * @param x The x coordinate.
 * @param y The y coordinate.
 */
public record Point(double x, double y) {
    public Point diff(Point other) {
        return new Point(x() - other.x(), y() - other.y());
    }

    @Override
    public String toString() {
        return String.format("{%.2f , %.2f}", x(), y());
    }
}
