package backend.model;

public class Rectangle<Color> implements Figure<Color> {

    private final int z;
    private final Painter<Color> painter;

    private Format<Color> format;
    private Point topLeft, bottomRight;

    public Rectangle(Point topLeft, Point bottomRight, int z, Format<Color> format, Painter<Color> painter) {
        this.topLeft = topLeft;
        this.bottomRight = bottomRight;
        this.z = z;
        setFormat(format);
        this.painter = painter;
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
    public void setFormat(Format<Color> format) {
        this.format = new Format<>(format);
    }

    @Override
    public void draw(boolean selected) {
        double width = topLeft.diff(bottomRight).abs().x();
        double height = topLeft.diff(bottomRight).abs().y();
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

    protected Point getTopLeft() {
        return topLeft;
    }

    protected Point getBottomRight() {
        return bottomRight;
    }
}
