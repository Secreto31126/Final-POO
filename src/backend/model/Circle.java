package backend.model;

public class Circle<Color> extends Ellipse<Color> {

    public Circle(Point starPoint, Point endPoint, Format<Color> format, Painter<Color> painter) {
        super(
            new Point(starPoint.x() - starPoint.dist(endPoint), starPoint.y() - starPoint.dist(endPoint)),
            new Point(starPoint.x() + starPoint.dist(endPoint), starPoint.y() + starPoint.dist(endPoint)),
            format,
            painter);
    }

    @Override
    public String toString() {
        return String.format("Círculo [Centro: %s, Radio: %.2f]", getCenterPoint(), getsMinorAxis());
    }

}
