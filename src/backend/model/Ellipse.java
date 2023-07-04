package backend.model;

public class Ellipse<Color> implements Figure<Color> {

    /**
     * Represents the horizontal axis of the ellipse.
     */
    private final double sMayorAxis;
    /**
     * Represents the vertical axis of the ellipse.
     */
    private final double sMinorAxis;
    private final Format<Color> format;
    private final Painter<Color> painter;

    private Point centerPoint;

    public Ellipse(Point centerPoint, double sMayorAxis, double sMinorAxis, Format<Color> format, Painter<Color> painter) {
        this.centerPoint = centerPoint;
        this.sMayorAxis = sMayorAxis;
        this.sMinorAxis = sMinorAxis;
        this.format = format;
        this.painter = painter;
    }
    
    public Point getCenterPoint() {
        return centerPoint;
    }
    
    public double getsMayorAxis() {
        return sMayorAxis;
    }
    
    public double getsMinorAxis() {
        return sMinorAxis;
    }
    
    @Override
    public Format<Color> getFormat() {
        return format;
    }
    
    @Override
    public void draw(boolean selected) {
        double x = centerPoint.x()- (sMayorAxis / 2);
        double y = centerPoint.y() - (sMinorAxis / 2);
		double height = sMayorAxis;
		double width = sMinorAxis;
        painter.paint(x, y, width, height, format, selected);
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
        return String.format("Elipse [Centro: %s, DMayor: %.2f, DMenor: %.2f]", centerPoint, sMayorAxis, sMinorAxis);
    }

}
