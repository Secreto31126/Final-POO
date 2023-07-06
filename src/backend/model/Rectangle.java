package backend.model;

import java.util.ArrayList;
import java.util.List;

public class Rectangle<Color> implements Figure<Color> {

    private final Painter<Color> painter;
    
    private int z;
    private Format<Color> format;
    private Point topLeft, bottomRight;
    private boolean visible = true;
    private List<Rectangle<Color>> versions;
    private int index = -1;

    public Rectangle(Point topLeft, Point bottomRight, int z, Format<Color> format, Painter<Color> painter) {
        this.topLeft = topLeft;
        this.bottomRight = bottomRight;
        this.z = z;
        this.format = new Format<>(format);
        this.painter = painter;
        this.versions = new ArrayList<>();
        register();
    }

    /**
     * Just a version figure, not paintable, just to have its information.
     * 
     * @param topLeft
     * @param bottomRight
     * @param z
     * @param format
     */
    private Rectangle(Point topLeft, Point bottomRight, int z, Format<Color> format, boolean visible) {
        this.topLeft = topLeft;
        this.bottomRight = bottomRight;
        this.z = z;
        this.format = new Format<>(format);
        this.visible = visible;
        this.painter = null;
        this.versions = null;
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
        register();
    }
    
    @Override
    public boolean isVisible() {
        return visible;
    }
    
    @Override
    public void errase() {
        visible = false;
        register();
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
        register();
    }
    
    @Override
    public boolean contains(double x, double y) {
        return x > topLeft.x() && x < bottomRight.x() &&
        y > topLeft.y() && y < bottomRight.y();
    }

    @Override
    public void backward() {
        if(index == 0) {
            throw new TimeLineException("backwards");
        }
        index--;
        mimic();
    }

    @Override
    public void forward() {
        if(index == versions.size()) {
            throw new TimeLineException("forward");
        }
        index++;
        mimic();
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
    
    protected void mimic() {
        Rectangle<Color> otherRect = this.versions.get(index);
        this.topLeft = otherRect.getTopLeft();
        this.bottomRight = otherRect.getBottomRight();
        setFormat(otherRect.getFormat());
        this.z = otherRect.getZ();
        this.visible = otherRect.isVisible();
    }

    /**
     * Register must be done after a modification, not before.
     */
    private void register() {
        this.versions = this.versions.subList(0, ++index);
        this.versions.add(new Rectangle<>(topLeft, bottomRight, z, format, visible));
    }
}
