package backend.model;

public class Circle<Color> extends Ellipse<Color> {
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
        return String.format("Círculo [Centro: %s, Radio: %.2f]", getCenterPoint(), getsMinorAxis());
    }
}
