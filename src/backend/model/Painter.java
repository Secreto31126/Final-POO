package backend.model;

@FunctionalInterface
public interface Painter<Color> {
    /**
     * El painter siempre pinta arriba de lo anterior
     * 
     * @param x x-coordinate of top-left point of the figure.
     * @param y y-coordinate of top-left point of the figure.
     * @param width width of the figure.
     * @param height height of the figure.
     * @param format the format of the figure.
     * @param selected indicates whether the figure should be highlighted.
     */
    public void paint(double x, double y, double width, double height, Format<Color> format, boolean selected);
    
}
