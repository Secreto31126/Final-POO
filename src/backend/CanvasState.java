package backend;

import backend.model.TimeLineException;
import backend.model.Point;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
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
     * Stores a list of figures changed step by step.
     * 
     * @apiNote The first registry is null to allow undoing the first action.
     */
    private List<Figure<Color>> versions = Arrays.asList((Figure<Color>) null);

    /**
     * Stores the current index of the versions list.
     */
    private int index = 0;

    /**
     * Stores the VISIBLE layers of the canvas.
     */
    private ArrayList<Integer> layers = new ArrayList<>();

    /**
     * Functional interface to recieve figure updates.
     */
    @FunctionalInterface
    interface onUpdate<Color> {
        void notify(Figure<Color> figure);
    }

    /**
     * Add a figure to the canvas state.
     * 
     * @param figure The figure to add.
     */
    public void addFigure(Figure<Color> figure) {
        hash.putIfAbsent(figure.getZ(), new ArrayList<>());
        figure.setOnUpdate(this::register);
        hash.get(figure.getZ()).add(figure);
        // The initial register must be done manually
        register(figure);
    }

    /**
     * Remove a figure from the canvas, the figure remains but it isn't visible any
     * more.
     * 
     * @param figure The figure to remove.
     */
    public void deleteFigure(Figure<Color> figure) {
        figure.errase();
    }

    @Override
    public Iterator<Figure<Color>> iterator() {
        return getFigures().iterator();
    }

    /**
     * Get only the non-deleted figures with the given z-indexs.
     * 
     * Since we only need the method {@code contains()} to filter,
     * we can use any collection.
     * 
     * @param z The z-indexs to get.
     * @return The figures list.
     */
    public List<Figure<Color>> getFigures(Collection<Integer> z) {
        layers = new ArrayList<>(z.stream().toList());
        return hash.entrySet().stream()
                .filter(e -> layers.contains(e.getKey()))
                .map(e -> e.getValue())
                .flatMap(List::stream)
                .filter(Figure::isVisible)
                .toList();
    }

    /**
     * Get all the figures that contain the point.
     * 
     * @param p The point to check.
     * @return The figures that contain the point.
     */
    public List<Figure<Color>> getAll(Point p) {
        return figureContains(p).toList();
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

    private int setTimeTravel(int year) {
        if (year < 0) {
            throw new TimeLineException("backwards");
        }

        if (year >= versions.size()) {
            throw new TimeLineException("forward");
        }

        return index = year;
    }

    /**
     * Allows undoing if there are previous states.
     * 
     * @return true if there are no more states to undo.
     */
    public boolean backward() {
        Figure<Color> figure = versions.get(index);

        if (figure == null) {
            return true;
        }

        figure.backward();
        return setTimeTravel(index - 1) < 1;
    }

    /**
     * Allows to redo things in canvas if there are "future" changes.
     * 
     * @return true if there are no more states to redo.
     */
    public boolean forward() {
        versions.get(setTimeTravel(index + 1)).forward();
        return index >= versions.size() - 1;
    }

    /**
     * Get ALL the figures in the canvas state, including those that are not
     * visible to the user.
     * 
     * @return The figures stream.
     */
    private Stream<Figure<Color>> stream() {
        return hash.values().stream().flatMap(List::stream);
    }

    /**
     * Get all shown figures that contain the point.
     * 
     * @param p
     * @return a list of visible figures that contains the point.
     */
    private Stream<Figure<Color>> figureContains(Point p) {
        return stream().filter(f -> f.isVisible() && layers.contains(f.getZ()) && f.contains(p));
    }

    /**
     * Get all the visible figures in the canvas state as a list.
     * 
     * @return The figures list.
     */
    private List<Figure<Color>> getFigures() {
        return stream().filter(Figure::isVisible).toList();
    }

    /**
     * Records figures changes.
     * 
     * @apiNote Intended to be called as a callback from the figures,
     *          through the {@code onUpdate} interface.
     * 
     * @param figure the changed or added figure.
     */
    private void register(Figure<Color> figure) {
        this.versions = new ArrayList<>(versions.subList(0, ++index));
        versions.add(figure);
    }
}
