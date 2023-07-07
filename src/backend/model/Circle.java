package backend.model;

public class Circle<Color> extends Ellipse<Color> {

    private static int count = 1;

    public Circle(Point starPoint, Point endPoint, int z, Format<Color> format, Painter<Color> painter) {
        super(
                starPoint.diff(starPoint.dist(endPoint)),
                starPoint.add(starPoint.dist(endPoint)),
                z,
                format,
                painter);
    }

    @Override
    public String toString() {
        return String.format("Círculo %d", getID());
    }

    @Override
    public String withCoordinates() {
        return String.format("%s [Centro: %s, Radio: %.2f]", this, getCenterPoint(), getsMinorAxis());
    }

    @Override
    protected int getCount() {
        return count++;
    }
}
