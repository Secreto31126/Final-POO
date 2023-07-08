package backend.model;

/**
 * Store the coordinates of a point.
 * 
 * @param x The x coordinate.
 * @param y The y coordinate.
 */
public record Point(double x, double y) {
    /**
     * Calculates the absolute value of a point.
     * 
     * @return The absolute value of the point.
     */
    public Point abs() {
        return new Point(Math.abs(x()), Math.abs(y()));
    }

    /**
     * Negates a point
     * 
     * @return The negated point.
     */
    public Point neg() {
        return new Point(-x(), -y());
    }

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
     * @return The sum of the point and the double.
     */
    public Point add(double n) {
        return add(new Point(n, n));
    }

    /**
     * Subtracts two points.
     * 
     * @param other The other point.
     * @return The difference of the two points.
     */
    public Point diff(Point other) {
        return add(other.neg());
    }

    /**
     * Subtracts a double to both coordinates.
     * 
     * @param n The amount to subtract.
     * @return The difference of the point and the double.
     */
    public Point diff(double n) {
        return diff(new Point(n, n));
    }

    /**
     * Calculates the coordinal distances between two points.
     * 
     * @deprecated
     * @param other The other point.
     * @return The coordinal distances between the two points.
     */
    @Deprecated
    public Point diffAbs(Point other) {
        Point diffPoint = diff(other);
        return new Point(Math.abs(diffPoint.x()), Math.abs(diffPoint.y()));
    }

    /**
     * Multiplies a point by a double.
     * 
     * @param n The amount to multiply by.
     * @return The product of the point and the double.
     */
    public Point prod(double n) {
        return new Point(x() * n, y() * n);
    }

    /**
     * Divides a point by a double.
     * 
     * @apiNote Throws standard division by zero exception.
     * @param n The amount to divide by.
     * @return The divided point.
     */
    public Point div(double n) {
        return prod(1 / n);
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

    @Override
    public boolean equals(Object other) {
        if (other == this)
            return true;
        if (!(other instanceof Point point))
            return false;
        return x() == point.x() && y() == point.y();
    }
}
