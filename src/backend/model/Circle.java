package backend.model;

public class Circle<Color> extends Ellipse<Color> {

    public Circle(Point centerPoint, double radius, int z, Format<Color> format, Painter<Color> painter) {
        super(centerPoint, radius, radius, z, format, painter);
    }

    @Override
    public String toString() {
        return String.format("Círculo [Centro: %s, Radio: %.2f]", getCenterPoint(), getsMinorAxis());
    }
    
}
