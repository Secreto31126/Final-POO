package frontend;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

/**
 * No sé dónde documentar esto, así que lo dejo acá:
 * 
 * La clase se divide en 2 partes fundamentales:
 * 
 * 1. Los métodos públicos, que se pueden interpretar como getters de la
 * información necesaria para crear el Nodo. Estos solo deben generar el Nodo,
 * haciendo uso de la mayor* cantidad de variables posibles, para luego mandarlo
 * al método add que le corresponda.
 * 
 * 2. Los métodos privados add, que se pueden interpretar como setters de los
 * nodos creados en los métodos públicos. Estos aplican todos los modificadores
 * que correspondan y luego agregan el nodo al panel.
 * 
 * La razón para tal estricta división permite tener múltiples tipos de getters
 * (métodos públicos) y que todos puedan depender de los mismos setters (métodos
 * privados). Un ejemplo de esto son los métodos de ToggleButton, que pueden
 * recibir un string o una lista de ToggleButtons ya generados, pero ambos deben
 * ser agregados al ToggleGroup, lo que se hace en el add.
 * 
 * Esta división solo se aplica a los métodos que insertan al Pane.
 */
public class PaneCreator<T extends Pane> {
    // #region Variables

    private final T pane;
    private final Consumer<Node> addHook;

    private ToggleGroup toggleGroup;
    private Label label;

    // #endregion

    // #region Constructors

    /**
     * Creates a new PaneCreator.
     * 
     * <pre>
     * VBox menu = new PaneCreator<>(VBox::new, 10, 5, "-fx-background-color: #999",
     *         node -> {
     *             node.setCursor(Cursor.HAND);
     *             node.setMinWidth(10);
     *         })
     *         .addToggleGroup((obs, old, shinny) -> {
     *             System.out.println("Selected " + shinny.toString());
     *         })
     *         .useLabel("My Button")
     *         .addToggleButton("Toggle Button")
     *         .addToggleButton("Another")
     *         .withLabel("My other Button")
     *         .endToggleGroup()
     *         .addSlider(0, 100, 50, (obs, old, shinny) -> {
     *             System.out.println("Slider value: " + shinny.doubleValue());
     *         })
     *         .finish();
     * 
     * // Not all methods are available.
     * menu.setPrefWidth(100);
     * </pre>
     * 
     * @param pane    The pane to use
     * @param spacing The spacing to apply to the pane
     * @param padding The padding to apply to the pane
     * @param style   The CSS style to apply to the pane
     * @param addHook A hook to execute before adding a node
     */
    public PaneCreator(Function<Double, T> pane, double spacing, int padding, String style, Consumer<Node> addHook) {
        this.pane = pane.apply(spacing);
        this.pane.setPadding(new Insets(padding));
        this.pane.setStyle(style);
        this.addHook = addHook;
    }

    // #endregion

    // #region Functional Interface

    @FunctionalInterface
    public interface RealisticEventHandler<T extends Node> {
        void handle(T t, ActionEvent event);
    }

    @FunctionalInterface
    public interface NotSoRealisticEventHandlerWithValues<T extends Node, V> {
        void handle(T t, V value, ActionEvent event);
    }

    @FunctionalInterface
    public interface FineTune<T extends Node> {
        void guitar(T t);
    }

    private <U extends Node> FineTune<U> noop() {
        return t -> {
        };
    }

    // #endregion

    // #region ToggleButtons

    /**
     * Setup a toggle group to the pane.
     * 
     * @return Self, for chaining
     */
    public PaneCreator<T> addToggleGroup() {
        toggleGroup = new ToggleGroup();
        return this;
    }

    /**
     * Setup a toggle group to the pane, and add a
     * selected toggle property listener to the group.
     * 
     * @param listener The listener to add
     * @return Self, for chaining
     */
    public PaneCreator<T> addToggleGroup(ChangeListener<? super Toggle> listener) {
        addToggleGroup();
        toggleGroup.selectedToggleProperty().addListener(listener);
        return this;
    }

    public PaneCreator<T> endToggleGroup() {
        toggleGroup = null;
        return this;
    }

    public PaneCreator<T> addToggleButton(String s) {
        return addToggleButton(s, noop());
    }

    public PaneCreator<T> addToggleButton(String s, FineTune<ToggleButton> tune) {
        return add(new ToggleButton(s), tune);
    }

    public PaneCreator<T> addToggleButtons(List<ToggleButton> buttons) {
        return addToggleButtons(buttons, noop());
    }

    public PaneCreator<T> addToggleButtons(List<ToggleButton> buttons, FineTune<ToggleButton> tune) {
        buttons.forEach(e -> add(e, tune));
        return this;
    }

    // #endregion

    // #region Buttons

    public PaneCreator<T> addButton(String s, RealisticEventHandler<Button> handler) {
        return addButton(s, handler, noop());
    }

    public PaneCreator<T> addButton(String s, RealisticEventHandler<Button> handler, FineTune<Button> tune) {
        return add(new Button(s), handler, tune);
    }

    // #endregion

    // #region Sliders

    /**
     * Creates a slider with default values.
     * 
     * @param min      The minimum value of the slider
     * @param max      The maximum value of the slider
     * @param value    The initial value of the slider
     * @param listener The listener to add to the slider
     * @return Self, for chaining
     */
    public PaneCreator<T> addSlider(double min, double max, double value, ChangeListener<? super Number> listener) {
        return addSlider(min, max, value, listener, noop());
    }

    /**
     * Creates a slider with default values.
     * Allows to fine tune the slider.
     * They might or might not match the original values :)
     * 
     * @param min      The minimum value of the slider
     * @param max      The maximum value of the slider
     * @param value    The initial value of the slider
     * @param listener The listener to add to the slider
     * @param tune     The fine tune to apply to the slider
     * @return Self, for chaining
     */
    public PaneCreator<T> addSlider(double min, double max, double value, ChangeListener<? super Number> listener,
            FineTune<Slider> tune) {
        return addSlider(
                min,
                max,
                value,
                true,
                true,
                Math.abs((max - min) / 5),
                Math.abs((max - min) / 50),
                Math.abs((max - min) / 50),
                true,
                listener,
                tune);
    }

    /*
     * Too much to document, just read the code :)
     */
    public PaneCreator<T> addSlider(double min, double max, double value, boolean showTicks, boolean showTickLabels,
            double majorTick, double minorTick, double blockIncrement, boolean snapToTicks,
            ChangeListener<? super Number> listener, FineTune<Slider> tune) {
        return add(new Slider(min, max, value), showTicks, showTickLabels, majorTick,
                minorTick, blockIncrement, snapToTicks, listener, tune);
    }

    // #endregion

    // #region ColorPickers

    public PaneCreator<T> addColorPicker(Color defaultColor, RealisticEventHandler<ColorPicker> handler) {
        return add(new ColorPicker(defaultColor), handler);
    }

    // #endregion

    // #region ChoiceBoxes

    public <U> PaneCreator<T> addChoiceBox(List<U> options, RealisticEventHandler<ChoiceBox<U>> handler) {
        return addChoiceBox(options, 0, handler);
    }

    public <U> PaneCreator<T> addChoiceBox(List<U> options, int initial, RealisticEventHandler<ChoiceBox<U>> handler) {
        return add(new ChoiceBox<U>(), options, initial, handler);
    }

    // #endregion

    // #region CheckBox

    /**
     * Adds multiple check boxes to the pane.
     * 
     * @param list     The list of objects to use in the check boxes (.toString())
     * @param selected Whether the check boxes should be selected by default
     * @param handler  The handler to add to the check boxes
     * @return Self, for chaining
     */
    public <V> PaneCreator<T> addCheckBoxes(List<V> list, boolean selected,
            NotSoRealisticEventHandlerWithValues<CheckBox, V> handler) {
        list.forEach(o -> addCheckBox(o, selected, handler));
        return this;
    }

    /**
     * Adds a check box to the pane.
     * 
     * @param value    The text of the check box
     * @param selected Whether the check box should be selected by default
     * @param handler  The handler to add to the check box
     * @return
     */
    public <V> PaneCreator<T> addCheckBox(V value, boolean selected,
            NotSoRealisticEventHandlerWithValues<CheckBox, V> handler) {
        return add(new CheckBox(value.toString()), value, selected, handler);
    }

    // #endregion

    // #region Labels

    /**
     * Prepends a label to the next node.
     * Fine tunes the label.
     * 
     * @param s    The text of the label.
     * @param tune The fine tune to apply to the label.
     * @return Self, for chaining
     */
    public PaneCreator<T> useLabel(String s, FineTune<Label> tune) {
        label = new Label(s);
        tune.guitar(label);
        return this;
    }

    /**
     * Prepends a label to the next node.
     * 
     * @param s The text of the label.
     * @return Self, for chaining
     */
    public PaneCreator<T> useLabel(String s) {
        return useLabel(s, noop());
    }

    /**
     * Postpends a label to the previous node.
     * Fine tunes the label.
     * 
     * @param s    The text of the label.
     * @param tune The fine tune to apply to the label.
     * @return Self, for chaining
     */
    public PaneCreator<T> withLabel(String s, FineTune<Label> tune) {
        Optional<Node> last = pane.getChildren().stream().reduce((a, b) -> b);

        if (!last.isPresent()) {
            throw new IllegalStateException("No node to add label to");
        }

        Label label = new Label(s);
        tune.guitar(label);

        return add(label, last.get());
    }

    /**
     * Postpends a label to the previous node.
     * 
     * @param s The text of the label.
     * @return Self, for chaining
     */
    public PaneCreator<T> withLabel(String s) {
        return withLabel(s, noop());
    }

    // #endregion

    // #region Adders Interceptors

    /**
     * Adds a node to the pane, applying the default CSS.
     * 
     * @param node The node to add
     * @return Self, for chaining
     */
    private PaneCreator<T> add(Node node) {
        // Prepend label
        if (this.label != null) {
            add(this.label, node);
        }

        addHook.accept(node);
        pane.getChildren().add(node);
        return this;
    }

    /**
     * Adds a toggle button to the pane.
     * Groups the button if a toggle group exists.
     * 
     * @param button The button to add
     * @return Self, for chaining
     */
    private PaneCreator<T> add(ToggleButton button, FineTune<ToggleButton> tune) {
        if (toggleGroup != null) {
            button.setToggleGroup(toggleGroup);
        }

        tune.guitar(button);
        return add((Node) button);
    }

    /**
     * Adds a button to the pane.
     * Adds the handler to the button.
     * 
     * @param button  The button to add
     * @param handler The handler to add to the button
     * @return Self, for chaining
     */
    private PaneCreator<T> add(Button button, RealisticEventHandler<Button> handler, FineTune<Button> tune) {
        button.setOnAction(event -> handler.handle(button, event));
        tune.guitar(button);
        return add((Node) button);
    }

    /**
     * Adds a slider to the pane.
     * Adds the slider properties.
     * Adds the listener to the slider.
     * 
     * @param slider   The slider to add
     * @param [...]    Some slider properties
     * @param listener The listener to add to the slider
     * @return Self, for chaining
     */
    private PaneCreator<T> add(Slider slider, boolean showTicks, boolean showTickLabels, double majorTick,
            double minorTick, double blockIncrement, boolean snapToTicks, ChangeListener<? super Number> listener,
            FineTune<Slider> tune) {
        slider.setShowTickMarks(true);
        slider.setShowTickLabels(true);
        slider.setMajorTickUnit(10);
        slider.setMinorTickCount(1);
        slider.setBlockIncrement(1);
        slider.setSnapToTicks(true);
        slider.valueProperty().addListener(listener);
        tune.guitar(slider);
        return add((Node) slider);
    }

    /**
     * Adds a color picker to the pane.
     * Adds the handler to the color picker.
     * 
     * @param colorPicker The color picker to add
     * @param handler     The handler to add to the color picker
     * @return Self, for chaining
     */
    private PaneCreator<T> add(ColorPicker colorPicker, RealisticEventHandler<ColorPicker> handler) {
        colorPicker.setOnAction(event -> handler.handle(colorPicker, event));
        return add((Node) colorPicker);
    }

    /**
     * Adds a choice box to the pane.
     * Adds the options to the choice box.
     * Adds the handler to the choice box.
     * Sets the initial value of the choice box.
     * 
     * @param choiceBox The choice box to add
     * @param options   The options to add to the choice box
     * @param handler   The handler to add to the choice box
     * @return Self, for chaining
     */
    private <U> PaneCreator<T> add(ChoiceBox<U> choiceBox, List<U> options, int initial,
            RealisticEventHandler<ChoiceBox<U>> handler) {
        choiceBox.getItems().addAll(options);
        choiceBox.setOnAction(event -> handler.handle(choiceBox, event));
        choiceBox.getSelectionModel().select(initial);
        return add((Node) choiceBox);
    }

    /**
     * Adds a check box to the pane.
     * Sets the selected property of the check box.
     * Adds the handler to the check box.
     * 
     * @param checkBox The check box to add
     * @param handler  The handler to add to the check box
     * @return Self, for chaining
     */
    private <U> PaneCreator<T> add(CheckBox checkBox, U value, boolean selected,
            NotSoRealisticEventHandlerWithValues<CheckBox, U> handler) {
        checkBox.setSelected(selected);
        checkBox.setOnAction(event -> handler.handle(checkBox, value, event));
        return add((Node) checkBox);
    }

    /**
     * Adds a label to the pane.
     * Sets the label for the node.
     * 
     * @apiNote This breaks the idea of maxed out getters, but since the label must
     *          be associated with another node (which could be considered part of
     *          the class' internal state), it's better to let it be.
     * 
     * @param label The label to add
     * @param node  The node to associate with the label
     * @return Self, for chaining
     */
    private PaneCreator<T> add(Label label, Node node) {
        this.label = null;
        label.setLabelFor(node);
        return add((Node) label);
    }

    // #endregion

    // #region Finishers

    /**
     * Returns the pane.
     * 
     * @return The pane
     */
    public T finish() {
        return pane;
    }

    // #endregion
}
