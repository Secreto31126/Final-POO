package backend.model;

import backend.Figure;

public class Rectangle<Color> extends Figure<Color> {

    private Point topLeft, bottomRight;

    private static int count = 1;

    public Rectangle(Point topLeft, Point bottomRight, int z, Format<Color> format, Painter<Color> painter) {
        super(z, format, painter);
        this.topLeft = topLeft;
        this.bottomRight = bottomRight;
    }

    @Override
    public void draw(boolean selected) {
        double width = topLeft.diff(bottomRight).abs().x();
        double height = topLeft.diff(bottomRight).abs().y();
        getPainter().paint(topLeft.x(), topLeft.y(), width, height, getFormat(), selected);
    }

    @Override
    public void move(Point diffPoint) {
        topLeft = topLeft.add(diffPoint);
        bottomRight = bottomRight.add(diffPoint);
    }

    @Override
    public boolean contains(double x, double y) {
        return x > topLeft.x() && x < bottomRight.x() &&
                y > topLeft.y() && y < bottomRight.y();
    }

    @Override
    public String toString() {
        return String.format("Rectángulo %d", getID());
    }

    @Override
    public String withCoordinates() {
        return String.format("%s [ %s , %s ]", this, topLeft, bottomRight);
    }

    protected Point getTopLeft() {
        return topLeft;
    }

    protected Point getBottomRight() {
        return bottomRight;
    }

    @Override
    protected int getCount() {
        return count++;
    }

}
