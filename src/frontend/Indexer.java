package frontend;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javafx.scene.control.ChoiceBox;
import javafx.scene.layout.HBox;

public class Indexer {
    private final Set<Integer> allIndexes;
    private final Set<Integer> activeIndexes;

    private int index = 0;

    /**
     * Creates a new indexer with the given indexes
     * 
     * @param allIndexes The indexes to use
     */
    public Indexer(List<Integer> allIndexes) {
        this.allIndexes = new HashSet<>(allIndexes);
        this.activeIndexes = this.allIndexes;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int i) {
        throwIfIllegalIndex(i);
        this.index = i;
    }

    public boolean toogleIndex(int i) {
        throwIfIllegalIndex(i);

        if (activeIndexes.contains(i)) {
            activeIndexes.remove(i);
            return false;
        } else {
            activeIndexes.add(i);
            return true;
        }
    }

    public Set<Integer> getAllIndexes() {
        return allIndexes;
    }

    public Set<Integer> getActiveIndexes() {
        return activeIndexes;
    }

    public ChoiceBox<Integer> getChoiceBox() {
        ChoiceBox<Integer> indexButton = new ChoiceBox<>();

        for (int i : getAllIndexes()) {
            indexButton.getItems().add(i);
        }

        return indexButton;
    }

    public HBox getCheckBox() {
        HBox hBox = new HBox();
        for (int i : getAllIndexes()) {
            ChoiceBox<Integer> indexButton = new ChoiceBox<>();
            indexButton.setOnAction(e -> toogleIndex(i));
            indexButton.getItems().add(i);
        }
        return hBox;
    }

    private void throwIfIllegalIndex(int i) {
        if (!allIndexes.contains(i)) {
            throw new IllegalArgumentException("Index " + i + " is not a legal index");
        }
    }
}
