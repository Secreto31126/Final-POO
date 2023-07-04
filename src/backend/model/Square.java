package backend.model;

public class Square<Color> extends Rectangle<Color> {

    public Square(Point topLeft, double size, Format<Color> format, Painter<Color> painter) {
        super(topLeft, new Point(topLeft.x() + size, topLeft.y() + size), format, painter);
    }

    @Override
    public String toString() {
        return String.format("Cuadrado [ %s , %s ]", getTopLeft(), getBottomRight());
    }

}
