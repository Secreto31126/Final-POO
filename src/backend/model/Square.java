package backend.model;

public class Square<Color> extends Rectangle<Color> {

    public Square(Point topLeft, double size, int z, Format<Color> format, Painter<Color> painter) {
        super(topLeft, new Point(topLeft.x() + size, topLeft.y() + size), z, format, painter);
    }

    @Override
    public String toString() {
        return String.format("Cuadrado [ %s , %s ]", getTopLeft(), getBottomRight());
    }
}
