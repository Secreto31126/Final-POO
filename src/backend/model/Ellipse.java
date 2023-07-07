package backend.model;

import backend.Figure;

public class Ellipse<Color> extends Figure<Color> {

    /**
     * Represents the horizontal axis of the ellipse.
     */
    private final double sMayorAxis;
    /**
     * Represents the vertical axis of the ellipse.
     */
    private final double sMinorAxis;

    private Point centerPoint;

    private static int count = 1;

    public Ellipse(Point startPoint, Point endPoint, int z, Format<Color> format, Painter<Color> painter) {
        super(z, format, painter);

        Point diffPoint = endPoint.diff(startPoint);
        Point addPoint = endPoint.add(startPoint);

        this.centerPoint = addPoint.div(2);
        this.sMayorAxis = Math.abs(diffPoint.x());
        this.sMinorAxis = Math.abs(diffPoint.y());
    }

    @Override
    public void draw(boolean selected) {
        double x = centerPoint.x() - (sMayorAxis / 2);
        double y = centerPoint.y() - (sMinorAxis / 2);
        getPainter().paint(x, y, sMayorAxis, sMinorAxis, getFormat(), selected);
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
    public String toString() {
        return String.format("Elipse %d", getID());
    }

    @Override
    public String withCoordinates() {
        return String.format("%s [Centro: %s, DMayor: %.2f, DMenor: %.2f]", this, centerPoint, sMayorAxis, sMinorAxis);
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

    @Override
    protected int getCount() {
        return count++;
    }

}
