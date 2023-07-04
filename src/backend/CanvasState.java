package backend;

import backend.model.Figure;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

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
        List<Figure<Color>> figures = new ArrayList<>();

        for (ArrayList<Figure<Color>> figureList : hash.values()) {
            figures.addAll(figureList);
        }

        return figures.iterator();
    }
}
