package backend.model;

public class Rectangle<Color> implements Figure<Color> {

    private final int z;
    private final Format<Color> format;
    private final Painter<Color> painter;

    private Point topLeft, bottomRight;

    public Rectangle(Point topLeft, Point bottomRight, int z, Format<Color> format, Painter<Color> painter) {
        this.topLeft = topLeft;
        this.bottomRight = bottomRight;
        this.z = z;
        this.format = new Format<>(format);
        this.painter = painter;
    }

    public Point getTopLeft() {
        return topLeft;
    }

    public Point getBottomRight() {
        return bottomRight;
    }

    @Override
    public int getZ() {
        return z;
    }

    @Override
    public Format<Color> getFormat() {
        return format;
    }

    @Override
    public void draw(boolean selected) {
        double width = Math.abs(topLeft.x() - bottomRight.x());
        double height = Math.abs(topLeft.y() - bottomRight.y());
        painter.paint(topLeft.x(), topLeft.y(), width, height, format, selected);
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
        return String.format("Rectángulo [ %s , %s ]", topLeft, bottomRight);
    }

}
