package backend.model;

public class Rectangle<Color> implements Figure<Color> {
    private final Point topLeft, bottomRight;
    private final int z;
    private final Format<Color> format;
    private final Painter<Color> painter;


    public Rectangle(Point topLeft, Point bottomRight, int z, Format<Color> format, Painter<Color> painter) {
        this.topLeft = topLeft;
        this.bottomRight = bottomRight;
        this.z = z;
        this.format = format;
        this.painter = painter;
    }

    public Point getTopLeft() {
        return topLeft;
    }

    public Point getBottomRight() {
        return bottomRight;
    }
    
    public void draw(boolean selected) {
        double width = Math.abs(topLeft.getX() - bottomRight.getX());
        double height = Math.abs(topLeft.getY() - bottomRight.getY());
        painter.paint(topLeft.x, topLeft.y, width, height, format, selected);
    }
    
    @Override
    public void move(Point diffPoint) {
        topLeft.x += diffPoint.x;
        bottomRight.x += diffPoint.x;
        topLeft.y += diffPoint.y;
        bottomRight.y += diffPoint.y;
    }
    
    public int getZ() {
        return z;
    }
    
    public boolean contains(double x, double y) {
        return x > topLeft.getX() && x < bottomRight.getX() &&
					y > topLeft.getY() && y < bottomRight.getY();
    }

    @Override
    public String toString() {
        return String.format("Rectángulo [ %s , %s ]", topLeft, bottomRight);
    }
}
