package backend.model;

/**
 * Store the coordinates of a point.
 * 
 * @param x The x coordinate.
 * @param y The y coordinate.
 */
public record Point(double x, double y) {
    /**
     * Adds two points together.
     * 
     * @param other The other point.
     * @return The sum of the two points.
     */
    public Point add(Point other) {
        return new Point(x() + other.x(), y() + other.y());
    }

    /**
     * Adds a double to both coordinates.
     * 
     * @param n The amount to add.
     * @return The sum of the two points.
     */
    public Point add(double n) {
        return new Point(x() + n, y() + n);
    }

    /**
     * Subtracts two points.
     * 
     * @param other The other point.
     * @return The difference of the two points.
     */
    public Point diff(Point other) {
        return new Point(x() - other.x(), y() - other.y());
    }

    /**
     * Calculates the coordinal distances between two points.
     * 
     * @deprecated
     * @param other The other point.
     * @return The coordinal distances between the two points.
     */
    public Point diffAbs(Point other) {
        Point diffPoint = diff(other);
        return new Point(Math.abs(diffPoint.x()), Math.abs(diffPoint.y()));
    }

    /**
     * Calculates the linear distance between two points.
     * 
     * @param other The other point.
     * @return The linear distance between the two points.
     */
    public double dist(Point other) {
        Point diffPoint = diff(other);
        return Math.sqrt(Math.pow(diffPoint.x(), 2) + Math.pow(diffPoint.y(), 2));
    }

    @Override
    public String toString() {
        return String.format("{%.2f , %.2f}", x(), y());
    }
}
