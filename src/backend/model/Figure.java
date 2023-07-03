package backend.model;

public interface Figure<Color> {

    /**
     * Get the format of the figure.
     */
    // Format getFormat();

    /**
     * Draw the figure.
     * 
     * No me convence esta definición porque debería recibir el panel donde dibujar,
     * pero eso rompería la separación entre backend y frontend.
     */
    void draw(boolean selected);

    /**
     * Move the figure.
     */
    default void move(Point startPoint, Point endPoint) {
        move(startPoint.diff(endPoint));
    }

    void move(Point diffPoiny);

    /**
     * Get the figure layer.
     */
    int getZ();

    /**
     * Set the figure layer.
     */
    void setZ(int z);

    /**
     * Check if the figure contains the coordinates (x, y).
     */
    boolean contains(double x, double y);

    /**
     * Check if the figure contains the point.
     */
    default boolean contains(Point point) {
        return contains(point.getX(), point.getY());
    }

    default int compareTo(Figure<?> other) {
        return Integer.compare(getZ(), other.getZ());
    }

}
