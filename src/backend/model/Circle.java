package backend.model;

public class Circle<Color> extends Ellipse<Color> {

    public Circle(Point centerPoint, double radius, Format<Color> format, Painter<Color> painter) {
        super(centerPoint, radius, radius, format, painter);
    }

    @Override
    public String toString() {
        return String.format("Círculo [Centro: %s, Radio: %.2f]", getCenterPoint(), getsMinorAxis());
    }
    
}
