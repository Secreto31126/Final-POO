package backend.model;

import java.util.ArrayList;
import java.util.List;

public class Rectangle<Color> implements Figure<Color> {

    private final Painter<Color> painter;

    private int z;
    private Format<Color> format;
    private Point topLeft, bottomRight;
    private boolean visible = false;
    private List<CannonEvent<Rectangle<Color>, Color>> versions;
    private int index = -1;

    public Rectangle(Point topLeft, Point bottomRight, int z, Format<Color> format, Painter<Color> painter) {
        this.topLeft = topLeft;
        this.bottomRight = bottomRight;
        this.z = z;
        setFormat(format, false);
        this.painter = painter;
        this.versions = new ArrayList<>();
        register();
        this.visible = true;
        register();
    }

    @Override
    public int getZ() {
        return z;
    }

    @Override
    public void setZ(int z, boolean register) {
        this.z = z;
        if (register) {
            register();
        }
    }

    @Override
    public Format<Color> getFormat() {
        return format;
    }

    @Override
    public void setFormat(Format<Color> format, boolean register) {
        this.format = new Format<>(format);
        if (register) {
            register();
        }
    }

    @Override
    public boolean isVisible() {
        return visible;
    }

    @Override
    public void setVisibility(boolean visibility) {
        this.visible = visibility;
    }

    @Override
    public void errase() {
        setVisibility(false);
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
    }

    @Override
    public boolean contains(double x, double y) {
        return x > topLeft.x() && x < bottomRight.x() &&
                y > topLeft.y() && y < bottomRight.y();
    }

    @Override
    public void backward() {
        if (index == 0) {
            throw new TimeLineException("backwards");
        }
        index--;
        mimic();
    }

    @Override
    public void forward() {
        if (index + 1 == versions.size()) {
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

    /**
     * Register must be done after a modification, not before.
     */
    private void register() {
        CannonEvent<Rectangle<Color>, Color> event = new CannonEvent<>(this);
        this.versions = new ArrayList<>(this.versions.subList(0, index + 1));
        this.versions.add(event);
        index++;
    }

    private void mimic() {
        versions.get(index).mimic(this);
    }
}
