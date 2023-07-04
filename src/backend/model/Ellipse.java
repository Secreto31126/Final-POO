package backend.model;

public class Ellipse<Color> implements Figure<Color> {
    protected final Point centerPoint;
    protected final double sMayorAxis, sMinorAxis;
    private final int z;
    private final Format<Color> format;
    private final Painter<Color> painter;

    public Ellipse(Point centerPoint, double sMayorAxis, double sMinorAxis, int z, Format<Color> format, Painter<Color> painter) {
        this.centerPoint = centerPoint;
        this.sMayorAxis = sMayorAxis;
        this.sMinorAxis = sMinorAxis;
        this.z = z;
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
    
    public void draw(boolean selected) {
        double x = centerPoint.getX()- (sMayorAxis / 2);
        double y = centerPoint.getY() - (sMinorAxis / 2);
		double height = sMayorAxis;
		double width = sMinorAxis;
        painter.paint(x, y, width, height, format, selected);
    }
    
    public void move(Point diffPoint) {
        centerPoint.x += diffPoint.getX();
        centerPoint.y += diffPoint.getY();
    }
    
    public int getZ() {
        return z;
    }
    
    public boolean contains(double x, double y) {
        return ((Math.pow(x - centerPoint.getX(), 2) / Math.pow(sMayorAxis, 2)) +
        (Math.pow(y - centerPoint.getY(), 2) / Math.pow(sMinorAxis, 2))) <= 0.30;
    }
    
    @Override
    public String toString() {
        return String.format("Elipse [Centro: %s, DMayor: %.2f, DMenor: %.2f]", centerPoint, sMayorAxis, sMinorAxis);
    }
}
