package backend;

import backend.model.Figure;
import backend.model.Point;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

public class CanvasState<Color> implements Iterable<Figure<Color>> {
    /**
     * Store the figures, sorted by z-index and insertion order.
     * 
     * TS comparison: { [number]: Figure<Color>[] }
     */
    private final SortedMap<Integer, ArrayList<Figure<Color>>> hash = new TreeMap<>();

    /**
     * Add a figure to the canvas state.
     * 
     * @param figure The figure to add.
     */
    public void addFigure(Figure<Color> figure) {
        hash.putIfAbsent(figure.getZ(), new ArrayList<>());
        hash.get(figure.getZ()).add(figure);
    }

    /**
     * Remove a figure from the canvas state.
     * 
     * @param figure The figure to remove.
     */
    public void deleteFigure(Figure<Color> figure) {
        hash.get(figure.getZ()).remove(figure);
    }

    @Override
    public Iterator<Figure<Color>> iterator() {
        return getFigures().iterator();
    }

    /**
     * Iterate only through the figures with the given z-indexs.
     * 
     * @param z_include The z-indexs to include.
     * @return The iterator.
     */
    public Iterator<Figure<Color>> iterator(List<Integer> z_include) {
        return getFigures(z_include).iterator();
    }

    /**
     * Get all the figures that contain the point.
     * 
     * @param p The point to check.
     * @return The figures that contain the point.
     */
    @SuppressWarnings("unchecked")
    public Figure<Color>[] getAll(Point p) {
        return figureContains(p).toArray(Figure[]::new);
    }

    /**
     * Get the highest z-index figure that contains the point.
     * 
     * @param p The point to check.
     * @return The figure that contains the point, or null if none.
     */
    public Figure<Color> getAny(Point p) {
        return figureContains(p).reduce((f, s) -> s).orElse(null);
    }

    private Stream<Figure<Color>> stream() {
        return getFigures().stream();
    }

    private Stream<Figure<Color>> figureContains(Point p) {
        return stream().filter(f -> f.contains(p));
    }

    private List<Figure<Color>> getFigures() {
        List<Figure<Color>> figures = new ArrayList<>();

        for (ArrayList<Figure<Color>> figureList : hash.values()) {
            figures.addAll(figureList);
        }

        return figures;
    }

    private List<Figure<Color>> getFigures(List<Integer> z) {
        List<Figure<Color>> figures = new ArrayList<>();
        hash.entrySet().stream().filter(e -> z.contains(e.getKey())).forEach(e -> figures.addAll(e.getValue()));
        return figures;
    }
}
