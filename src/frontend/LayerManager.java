package frontend;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class LayerManager implements Iterable<LayerManager.Layer> {
    private final Set<Layer> allLayers;
    private final Set<Layer> activeLayers;

    private Layer layer = new Layer(0);

    /**
     * Creates a new indexer with the given indexes
     * 
     * @param allIndexes The indexes to use
     */
    public LayerManager(List<Integer> allIndexes) {
        this.allLayers = new HashSet<>(allIndexes.stream().map(Layer::new).toList());
        this.activeLayers = new HashSet<>(this.allLayers);
    }

    public Layer getLayer() {
        return layer;
    }

    public void setIndex(Layer l) {
        throwIfIllegalLayer(l);
        this.layer = l;
    }

    public boolean toogleIndex(int i) {
        return toggleLayer(new Layer(i));
    }

    public boolean toggleLayer(Layer l) {
        throwIfIllegalLayer(l);

        if (activeLayers.contains(l)) {
            activeLayers.remove(l);
            return false;
        } else {
            activeLayers.add(l);
            return true;
        }
    }

    /**
     * Yes, the only purpose of this record is to add a nice toString method to the
     * ChoiceBox buttons
     */
    public record Layer(int i) {
        @Override
        public String toString() {
            return "Layer " + i;
        }

        @Override
        public boolean equals(Object o) {
            if (o == this)
                return true;
            if (!(o instanceof Layer other))
                return false;
            return i() == other.i();
        }
    }

    @Override
    public Iterator<Layer> iterator() {
        return allLayers.iterator();
    }

    public Set<Layer> getActiveLayers() {
        return activeLayers;
    }

    public Set<Integer> getActiveIndexes() {
        return getActiveLayers().stream().map(Layer::i).collect(Collectors.toSet());
    }

    private void throwIfIllegalLayer(Layer l) {
        if (!allLayers.contains(l)) {
            throw new IllegalArgumentException(l.toString() + " is not a legal index");
        }
    }
}
