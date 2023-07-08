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
     * The callback to notify timeline update.
     */
    private onTimeLineUpdate<Color> onTimeLineUpdate = null;

    /**
     * Functional interface to recieve figure updates.
     */
    @FunctionalInterface
    interface onUpdate<Color> {
        void notify(Figure<Color> figure);
    }

    /**
     * Functional interface to recieve layer updates.
     */
    @FunctionalInterface
    interface onLayerUpdate<Color> {
        void notify(Figure<Color> figure, int oldZ);
    }

    /**
     * Yes, this is yet another class to just get a nice toString.
     * 
     * It looked better when it was a record...
     */
    public static abstract class Pair<Color> {
        private final Figure<Color> figure;
        private final int remaining;

        public Pair(Figure<Color> figure, int remaining) {
            this.figure = figure;
            this.remaining = remaining;
        }

        public Figure<Color> figure() {
            return figure;
        }

        public int remaining() {
            return remaining;
        }

        public String getOrDefault() {
            return figure() != null ? figureString() : "";
        }

        protected abstract String figureString();

        public static class Right<Color> extends Pair<Color> {
            public Right(Figure<Color> figure, int remaining) {
                super(figure, remaining);
            }

            @Override
            protected String figureString() {
                return figure().nextCanonEvent();
            }

            @Override
            public String toString() {
                return String.format("(%d) %-40.40s", remaining(), getOrDefault());
            }
        }

        public static class Left<Color> extends Pair<Color> {
            public Left(Figure<Color> figure, int remaining) {
                super(figure, remaining);
            }

            @Override
            protected String figureString() {
                return figure().currentCanonEventDescription();
            }

            @Override
            public String toString() {
                return String.format("%40.40s (%d)", getOrDefault(), remaining());
            }
        }
    }

    /**
     * Functional interface to send timeline updates.
     */
    @FunctionalInterface
    public interface onTimeLineUpdate<Color> {
        /**
         * Notify the timeline update.
         * 
         * @param left  The pair (figure; number of steps available to undo).
         * @param right The number of steps available to redo.
         */
        void notify(Pair<Color> left, Pair<Color> right);
    }

    public void setOnTimeLineUpdate(onTimeLineUpdate<Color> onTimeLineUpdate) {
        this.onTimeLineUpdate = onTimeLineUpdate;
    }

    /**
     * Add a figure to the canvas state.
     * 
     * @param figure The figure to add.
     */
    public void addFigure(Figure<Color> figure) {
        pushFigure(figure);
        // The initial register must be done manually
        register(figure);
    }

    /**
     * Remove a figure from the canvas.
     * 
     * @apiNote The figure remains but it isn't visible any more.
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

        index = year;
        notifyTVA();

        return index;
    }

    /**
     * Allows undoing if there are previous states.
     * 
     * @return true if there are no more states to undo.
     */
    public void backward() {
        if (index < 1) {
            throw new TimeLineException("backwards");
        }

        versions.get(index).backward();
        setTimeTravel(index - 1);
    }

    public int remainingUndo() {
        /**
         * -1 isn't necessary since the first registry is null.
         */
        return index;
    }

    /**
     * Allows to redo things in canvas if there are "future" changes.
     * 
     * @return true if there are no more states to redo.
     */
    public void forward() {
        versions.get(setTimeTravel(index + 1)).forward();
    }

    public int remainingRedo() {
        return versions.size() - index - 1;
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
     * Add a figure to the canvas state.
     * 
     * @param figure The figure to add.
     */
    private void pushFigure(Figure<Color> figure) {
        hash.putIfAbsent(figure.getZ(), new ArrayList<>());
        figure.setOnUpdate(this::register);
        figure.setOnLayerUpdate(this::onLayerUpdate);
        hash.get(figure.getZ()).add(figure);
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
        notifyTVA();
    }

    /**
     * {@link https://es.wikipedia.org/wiki/Autoridad_de_Variaci%C3%B3n_Temporal}
     * 
     * @apiNote The TVA should be informed AFTER the index time traveled,
     *          since left and right are calculated from the current index.
     */
    private void notifyTVA() {
        if (onTimeLineUpdate != null) {
            int remainingUndo = remainingUndo();
            int remainingRedo = remainingRedo();

            Figure<Color> left = remainingUndo > 0 ? versions.get(index) : null;
            Figure<Color> right = remainingRedo > 0 ? versions.get(index + 1) : null;

            onTimeLineUpdate.notify(new Pair.Left<>(left, remainingUndo), new Pair.Right<>(right, remainingRedo));
        }
    }

    private void onLayerUpdate(Figure<Color> figure, int oldZ) {
        hash.get(oldZ).remove(figure);
        pushFigure(figure);
    }
}
