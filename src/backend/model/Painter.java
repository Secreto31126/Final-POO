package backend.model;

@FunctionalInterface
public interface Painter<Color> {
    /**
     * El painter siempre pinta arriba de lo anterior
     */
    public void paint(double x, double y, double width, double height, Format<Color> format, boolean selected);
    
}
