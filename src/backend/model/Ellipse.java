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
    private boolean visible = true;
    private List<Ellipse<Color>> versions;
    private int index = -1;

    public Ellipse(Point startPoint, Point endPoint, int z, Format<Color> format, Painter<Color> painter) {
        Point diffPoint = endPoint.diff(startPoint);
        Point addPoint = endPoint.add(startPoint);

        this.centerPoint = addPoint.div(2);
        this.sMayorAxis = Math.abs(diffPoint.x());
        this.sMinorAxis = Math.abs(diffPoint.y());
        this.z = z;
        this.format = new Format<>(format);
        this.painter = painter;
        this.versions = new ArrayList<>();
        register();
    }

    /**
     * Just a version figure, not paintable, just to have its information.
     * 
     * @param centerPoint
     * @param sMayorAxis
     * @param sMinorAxis
     * @param z
     * @param format
     */
    private Ellipse(Point centerPoint, double sMayorAxis, double sMinorAxis, int z, Format<Color> format, boolean visible) {
        this.centerPoint = centerPoint;
        this.sMayorAxis = sMayorAxis;
        this.sMinorAxis = sMinorAxis;
        this.z = z;
        this.format = new Format<>(format);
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
        double x = centerPoint.x() - (sMayorAxis / 2);
        double y = centerPoint.y() - (sMinorAxis / 2);
        painter.paint(x, y, sMayorAxis, sMinorAxis, format, selected);
    }

    @Override
    public void move(Point diffPoint) {
        centerPoint = centerPoint.add(diffPoint);
        register();
    }

    @Override
    public boolean contains(double x, double y) {
        return ((Math.pow(x - centerPoint.x(), 2) / Math.pow(sMayorAxis, 2)) +
                (Math.pow(y - centerPoint.y(), 2) / Math.pow(sMinorAxis, 2))) <= 0.30;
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

    protected void mimic() {
        Ellipse<Color> otherEllipse = this.versions.get(index);
        this.centerPoint = otherEllipse.getCenterPoint();
        this.format = otherEllipse.getFormat();
        this.z = otherEllipse.getZ();
        this.visible = otherEllipse.isVisible();
    }

    /**
     * Register must be done after a modification, not before.
     */
    private void register() {
        this.versions = this.versions.subList(0, ++index);
        this.versions.add(new Ellipse<>(centerPoint, sMayorAxis, sMinorAxis, z, format, visible));
    }
}
