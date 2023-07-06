package frontend;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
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
        return add(new ToggleButton(s));
    }

    public PaneCreator<T> addToggleButtons(List<ToggleButton> buttons) {
        buttons.forEach(this::add);
        return this;
    }

    // #endregion

    // #region Buttons

    public PaneCreator<T> addButton(String s, EventHandler<ActionEvent> handler) {
        return add(new Button(s), handler);
    }

    // #endregion

    // #region Sliders

    /**
     * Creates a slider with default values.
     * They might or might not match the original values :)
     * 
     * @param min      The minimum value of the slider
     * @param max      The maximum value of the slider
     * @param value    The initial value of the slider
     * @param listener The listener to add to the slider
     * @return
     */
    public PaneCreator<T> addSlider(double min, double max, double value, ChangeListener<? super Number> listener) {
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
                listener);
    }

    /*
     * Too much to document, just read the code :)
     */
    public PaneCreator<T> addSlider(double min, double max, double value, boolean showTicks, boolean showTickLabels,
            double majorTick, double minorTick, double blockIncrement, boolean snapToTicks,
            ChangeListener<? super Number> listener) {
        return add(new Slider(min, max, value), showTicks, showTickLabels, majorTick,
                minorTick, blockIncrement, snapToTicks, listener);
    }

    // #endregion

    // #region ColorPickers

    public PaneCreator<T> addColorPicker(Color defaultColor, EventHandler<ActionEvent> handler) {
        return add(new ColorPicker(defaultColor), handler);
    }

    // #endregion

    // #region ChoiceBoxes

    public PaneCreator<T> addChoiceBox(List<?> options, EventHandler<ActionEvent> handler) {
        return addChoiceBox(options, 0, handler);
    }

    public <U> PaneCreator<T> addChoiceBox(List<U> options, int initial, EventHandler<ActionEvent> handler) {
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
    public PaneCreator<T> addCheckBoxes(List<?> list, boolean selected, EventHandler<ActionEvent> handler) {
        list.forEach(o -> addCheckBox(o.toString(), selected, handler));
        return this;
    }

    /**
     * Adds a check box to the pane.
     * 
     * @param s        The text of the check box
     * @param selected Whether the check box should be selected by default
     * @param handler  The handler to add to the check box
     * @return
     */
    public PaneCreator<T> addCheckBox(String s, boolean selected, EventHandler<ActionEvent> handler) {
        return add(new CheckBox(s), selected, handler);
    }

    // #endregion

    // #region Labels

    /**
     * Prepends a label to the next node.
     * 
     * @param s The text of the label.
     * @return Self, for chaining
     */
    public PaneCreator<T> useLabel(String s) {
        label = new Label(s);
        return this;
    }

    /**
     * Postpends a label to the previous node.
     * 
     * @param s The text of the label.
     * @return Self, for chaining
     */
    public PaneCreator<T> withLabel(String s) {
        Optional<Node> last = pane.getChildren().stream().reduce((a, b) -> b);

        if (!last.isPresent()) {
            throw new IllegalStateException("No node to add label to");
        }

        return add(new Label(s), last.get());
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
    private PaneCreator<T> add(ToggleButton button) {
        if (toggleGroup != null) {
            button.setToggleGroup(toggleGroup);
        }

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
    private PaneCreator<T> add(Button button, EventHandler<ActionEvent> handler) {
        button.setOnAction(handler);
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
            double minorTick, double blockIncrement, boolean snapToTicks, ChangeListener<? super Number> listener) {
        slider.setShowTickMarks(true);
        slider.setShowTickLabels(true);
        slider.setMajorTickUnit(10);
        slider.setMinorTickCount(1);
        slider.setBlockIncrement(1);
        slider.setSnapToTicks(true);
        slider.valueProperty().addListener(listener);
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
    private PaneCreator<T> add(ColorPicker colorPicker, EventHandler<ActionEvent> handler) {
        colorPicker.setOnAction(handler);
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
            EventHandler<ActionEvent> handler) {
        choiceBox.getItems().addAll(options);
        choiceBox.setOnAction(handler);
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
    private PaneCreator<T> add(CheckBox checkBox, boolean selected, EventHandler<ActionEvent> handler) {
        checkBox.setSelected(selected);
        checkBox.setOnAction(handler);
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
