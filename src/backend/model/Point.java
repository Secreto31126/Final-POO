package backend.model;

public class Point {
    private final double x, y;

    public Point(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public Point diff(Point other) {
        return new Point(getX() - other.getX(), getY() - other.getY());
    }

    @Override
    public String toString() {
        return String.format("{%.2f , %.2f}", getX(), getY());
    }
}
