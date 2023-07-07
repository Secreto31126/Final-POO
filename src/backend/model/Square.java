package backend.model;

public class Square<Color> extends Rectangle<Color> {
    public Square(Point topLeft, Point bottomRight, int z, Format<Color> format, Painter<Color> painter) {
        super(
                topLeft,
                topLeft.add(Math.abs(bottomRight.diff(topLeft).y())),
                z,
                format,
                painter);
    }

    @Override
    public String toString() {
        return String.format("Cuadrado %d", getID());
    }

    @Override
    public String withCoordinates() {
        return String.format("%s [ %s , %s ]", this, getTopLeft(), getBottomRight());
    }
}
