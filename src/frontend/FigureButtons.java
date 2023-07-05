package frontend;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import backend.model.*;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ToggleButton;
import javafx.scene.paint.Color;

/**
 * Manages the figure buttons.
 * 
 * Upon creation, an EnumSet is created to store the relation between button
 * and figure. The method {@link #getButtons()} returns the list of buttons
 * created, and the method
 * {@link #createFigure(GraphicsContext, Point, Point, int, Format)}
 * creates the figure object selected by the user.
 * 
 * In order to get GraphicsContext's instance, the manager provides a
 * functional interface {@link SketchRules} which should return a
 * {@link Painter} to execute the commands.
 */
public class FigureButtons {
    private enum Buttons {
        ELLIPSE("Elipse", Ellipse::new, OVAL_SKETCH),
        CIRCLE("Círculo", Circle::new, OVAL_SKETCH),
        RECTANGLE("Retángulo", Rectangle::new, RECTANGLE_SKETCH),
        SQUARE("Cuadrado", Square::new, RECTANGLE_SKETCH);

        private final ToggleButton button;
        private final FigureFactory figure;
        private final SketchRules sketch;

        private Buttons(String name, FigureFactory figure, SketchRules rules) {
            this.button = new ToggleButton(name);
            this.figure = figure;
            this.sketch = rules;
        }

        public ToggleButton getButton() {
            return this.button;
        }

        public boolean isSelected() {
            return this.button.isSelected();
        }

        /**
         * Create the figure associated with the button.
         * 
         * @param gc The graphics context of the canvas.
         * @param s  The start point of the figure.
         * @param e  The end point of the figure.
         * @param z  The z-index of the figure.
         * @param f  The format of the figure.
         * @return The figure created.
         */
        public Figure<Color> create(GraphicsContext gc, Point s, Point e, int z, Format<Color> f) {
            return this.figure.create(s, e, z, f, this.sketch.rules(gc));
        }

        /**
         * Functional interface to create a figure.
         */
        @FunctionalInterface
        private interface FigureFactory {
            Figure<Color> create(Point startPoint, Point endPoint, int z, Format<Color> format, Painter<Color> painter);
        }

        /**
         * Functional interface to execute GraphicsContext's commands.
         */
        @FunctionalInterface
        private interface SketchRules {
            Painter<Color> rules(GraphicsContext gc);
        }
    }

    private final Set<FigureButtons.Buttons> menu = EnumSet.allOf(FigureButtons.Buttons.class);

    /**
     * Get an ArrayList of the ToggleButtons.
     * 
     * @apiNote Designed to be used in a ToggleGroup.
     * 
     * @return The list of buttons created.
     */
    public List<ToggleButton> getButtons() {
        return this.menu.stream().map(Buttons::getButton).collect(Collectors.toList());
    }

    /**
     * Creates the figure selected by the user.
     * 
     * @apiNote The method returns null if no figure button is selected.
     * @apiNote If more than one button is selected, the first one is used.
     * 
     * @param gc The graphics context of the canvas.
     * @param s  The start point of the figure.
     * @param e  The end point of the figure.
     * @param z  The z-index of the figure.
     * @param f  The format of the figure.
     */
    public Figure<Color> createFigure(GraphicsContext gc, Point s, Point e, int z, Format<Color> f) {
        Optional<Buttons> selected = this.menu.stream().filter(Buttons::isSelected).findFirst();
        return selected.isPresent() ? selected.get().create(gc, s, e, z, f) : null;
    }

    // #region Sketch Rules

    private static final Buttons.SketchRules RECTANGLE_SKETCH = (gc) -> {
        return (x, y, w, h, f, s) -> {
            setBrush(gc, f, s);
            gc.fillRect(x, y, w, h);
            gc.strokeRect(x, y, w, h);
        };
    };

    private static final Buttons.SketchRules OVAL_SKETCH = (gc) -> {
        return (x, y, w, h, f, s) -> {
            setBrush(gc, f, s);
            gc.fillOval(x, y, w, h);
            gc.strokeOval(x, y, w, h);
        };
    };

    private static void setBrush(GraphicsContext gc, Format<Color> format, boolean selected) {
        gc.setFill(format.getFillColor());
        gc.setStroke(selected ? Color.RED : format.getStrokeColor());
        gc.setLineWidth(format.getStrokeSize());
    }

    // #endregion
}
