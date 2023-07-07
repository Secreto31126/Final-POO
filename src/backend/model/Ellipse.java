package backend.model;

import java.util.ArrayList;
import java.util.List;

public class Ellipse<Color> implements Figure<Color> {

    /**
     * Represents the horizontal axis of the ellipse.
     */
    private final double sMayorAxis;
    /**
     * Represents the vertical axis of the ellipse.
     */
    private final double sMinorAxis;
    private final Painter<Color> painter;

    private int z;
    private Format<Color> format;
    private Point centerPoint;
    private boolean visible = false;
    private List<CannonEvent<Ellipse<Color>, Color>> versions;
    private int index = -1;

    public Ellipse(Point startPoint, Point endPoint, int z, Format<Color> format, Painter<Color> painter) {
        Point diffPoint = endPoint.diff(startPoint);
        Point addPoint = endPoint.add(startPoint);

        this.centerPoint = addPoint.div(2);
        this.sMayorAxis = Math.abs(diffPoint.x());
        this.sMinorAxis = Math.abs(diffPoint.y());
        setZ(z, false);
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
        double x = centerPoint.x() - (sMayorAxis / 2);
        double y = centerPoint.y() - (sMinorAxis / 2);
        painter.paint(x, y, sMayorAxis, sMinorAxis, format, selected);
    }

    @Override
    public void move(Point diffPoint) {
        centerPoint = centerPoint.add(diffPoint);
    }

    @Override
    public boolean contains(double x, double y) {
        return ((Math.pow(x - centerPoint.x(), 2) / Math.pow(sMayorAxis, 2)) +
                (Math.pow(y - centerPoint.y(), 2) / Math.pow(sMinorAxis, 2))) <= 0.30;
    }

    @Override
    public void backward() {
        if (index < 1) {
            throw new TimeLineException("backwards");
        }
        index--;
        mimic();
    }

    @Override
    public void forward() {
        if (index >= versions.size() - 1) {
            throw new TimeLineException("forward");
        }
        index++;
        mimic();
    }

    @Override
    public String toString() {
        return String.format("Elipse [Centro: %s, DMayor: %.2f, DMenor: %.2f]", centerPoint, sMayorAxis, sMinorAxis);
    }

    protected Point getCenterPoint() {
        return centerPoint;
    }

    protected double getsMayorAxis() {
        return sMayorAxis;
    }

    protected double getsMinorAxis() {
        return sMinorAxis;
    }

    /**
     * Register must be done after a modification, not before.
     */
    private void register() {
        CannonEvent<Ellipse<Color>, Color> event = new CannonEvent<>(this);
        this.versions = new ArrayList<>(this.versions.subList(0, index + 1));
        this.versions.add(event);
        index++;
    }

    private void mimic() {
        versions.get(index).mimic(this);
    }
}
