package backend.model;

public class Square<Color> extends Rectangle<Color> {
    public Square(Point topLeft, Point bottomRight, int z, Format<Color> format, Painter<Color> painter) {
        super(
                topLeft,
                new Point(
                        topLeft.x() + Math.abs(bottomRight.y() - topLeft.y()),
                        topLeft.y() + Math.abs(bottomRight.y() - topLeft.y())),
                z,
                format,
                painter);
    }

    @Override
    public String toString() {
        return String.format("Cuadrado [ %s , %s ]", getTopLeft(), getBottomRight());
    }
}
