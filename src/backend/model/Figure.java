package backend.model;

public interface Figure<Color> {

    /**
     * Get the format of the figure.
     */
    Format<Color> getFormat();

    /**
     * Draw the figure.
     * 
     * No me convence esta definición porque debería recibir el panel donde dibujar,
     * pero eso rompería la separación entre backend y frontend.
     * 
     * @param selected indicates whether the figure should be highlighted. 
     */
    void draw(boolean selected);

    /**
     * Move the figure.
     * 
     * @param startPoint the initial position of the figure.
     * @param endPoint the final position of the figure.
     */
    default void move(Point startPoint, Point endPoint) {
        move(startPoint.diff(endPoint));
    }

    /**
     * Move the figure according to difference.
     * 
     * @param diffPoint a point containing the difference to move.
     */
    void move(Point diffPoint);

    /**
     * Check if the figure contains the coordinates (x, y).
     * 
     * @param x the x coordinate of the point to check.
     * @param y the y coordinate of the point to check.
     */
    boolean contains(double x, double y);

    /**
     * Check if the figure contains the point.
     * 
     * @param point the point to check.
     */
    default boolean contains(Point point) {
        return contains(point.x(), point.y());
    }

}
