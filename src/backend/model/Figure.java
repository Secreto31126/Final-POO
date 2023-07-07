package backend.model;

import java.lang.Comparable;

public interface Figure<Color> extends Comparable<Figure<Color>>{
    /**
     * Functional interface to create a figure.
     */
    @FunctionalInterface
    interface FigureFactory {
        <Color> Figure<Color> create(Point startPoint, Point endPoint, int z, Format<Color> format,
                Painter<Color> painter);
    }

    /**
     * Get the layer of the figure.
     * 
     * @return the layer of the figure.
     */
    int getZ();

    void setZ(int z, boolean register);

    default void setZ(int z) {
        setZ(z, true);
    }

    /**
     * Get the format of the figure.
     * 
     * @return the format of the figure.
     */
    Format<Color> getFormat();

    /**
     * Copy a format.
     * 
     * @param format the format to copy.
     */
    void setFormat(Format<Color> format, boolean register);

    default void setFormat(Format<Color> format) {
        setFormat(format, true);
    }

    /**
     * Whether the figure should be shown.
     * 
     * @return the visibility status.
     */
    boolean isVisible();

    void setVisibility(boolean visibility);

    /**
     * Hide the figure.
     */
    void errase();

    /**
     * Draw the figure.
     * 
     * @param selected indicates whether the figure should be highlighted.
     */
    void draw(boolean selected);

    /**
     * Move the figure.
     * 
     * @param startPoint the initial position of the figure.
     * @param endPoint   the final position of the figure.
     */
    default void move(Point startPoint, Point endPoint) {
        move(endPoint.diff(startPoint));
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

    /**
     * Allows to show newer version of the figure.
     */
    void forward();

    /**
     * Allows to show older version of the figure.
     */
    void backward();

    @Override
    default int compareTo(Figure<Color> other) {
        return (getZ() > other.getZ() ? 1 : -1);
    }

    class CannonEvent<T extends Figure<Color>, Color> {

        private final int z;
        private final Format<Color> format;
        private final boolean visible;

        public CannonEvent(T figure) {
            this.z = figure.getZ();
            this.format = figure.getFormat();
            this.visible = figure.isVisible();
        }

        public void mimic(T figure) {
            figure.setFormat(format, false);
            figure.setZ(z, false);
            figure.setVisibility(visible);
        }

    }

    class TimeLineException extends RuntimeException {

        private static final String MESSAGE = "Yo, can't go ";

        public TimeLineException(String dir) {
            super(MESSAGE + dir);
        }

    }

}
