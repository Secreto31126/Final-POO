package frontend;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import backend.CanvasState;
import backend.model.*;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class PaintPane extends BorderPane {
	// #region Inner variables

	// BackEnd
	private final CanvasState<Color> canvasState;

	// Canvas y relacionados
	private final Canvas canvas = new Canvas(800, 600);
	private final GraphicsContext gc = canvas.getGraphicsContext2D();
	private final Consumer<String> statusConsumer;

	/**
	 * Figure buttons' manager
	 */
	private final FigureButtons figureButtons = new FigureButtons();

	/**
	 * The currently selected figure format.
	 */
	private Format<Color> format = new Format<Color>(Color.YELLOW, Color.BLACK, 1);

	/**
	 * Wether selection mode is active
	 */
	private boolean selectionMode;

	/**
	 * Wether copy mode is active
	 */
	private boolean copyMode;

	/**
	 * Punto de inicio de las acciones del mouse
	 */
	private Point startPoint;

	/**
	 * Figura seleccionada
	 */
	private Figure<Color> selectedFigure;

	/**
	 * Z-index de la figura
	 */
	private int z = 0;

	// #endregion

	/**
	 * Create a new PaintPane.
	 * 
	 * @param canvasState The canvas state manager.
	 * @param statusPane  The status pane, used to send string updates.
	 */
	public PaintPane(CanvasState<Color> canvasState, StatusPane statusPane) {
		this.canvasState = canvasState;
		this.statusConsumer = statusPane::updateStatus;

		setLeft(leftMenu());
		setRight(canvas());
		setBottom(null);
		setTop(null);
	}

	// #region Canvas

	private Canvas canvas() {
		canvas.setOnMousePressed(event -> {
			registerPoint(eventToPoint(event));
			mouseSelection(startPoint);
		});

		canvas.setOnMouseReleased(event -> {
			mouseDrawFigure(startPoint, eventToPoint(event));
		});

		canvas.setOnMouseClicked(event -> {
		});

		canvas.setOnMouseMoved(event -> {
			mouseMove(eventToPoint(event));
		});

		canvas.setOnMouseDragged(event -> {
			mouseDrag(eventToPoint(event));
		});

		return canvas;
	}

	// #endregion

	// #region Left Menu

	private VBox leftMenu() {
		List<ToggleButton> toggleButtons = leftMenuToggleButtons();
		List<Button> buttons = leftMenuButtons();
		Slider slider = leftMenuSlider();
		ColorPicker[] colorPickers = leftMenuColorPicker();

		VBox buttonsBox = new VBox(10);
		buttonsBox.getChildren().addAll(toggleButtons);
		buttonsBox.getChildren().addAll(buttons);
		buttonsBox.getChildren().add(slider);
		buttonsBox.getChildren().addAll(colorPickers);
		buttonsBox.setPadding(new Insets(5));
		buttonsBox.setStyle("-fx-background-color: #999");
		buttonsBox.setPrefWidth(100);

		for (Node button : buttonsBox.getChildren()) {
			button.setCursor(Cursor.HAND);
		}

		return buttonsBox;
	}

	private List<ToggleButton> leftMenuToggleButtons() {
		List<ToggleButton> buttons = new ArrayList<>();

		ToggleButton selectionButton = new ToggleButton("Seleccionar");
		buttons.add(selectionButton);

		buttons.addAll(figureButtons.getButtons());

		ToggleGroup group = new ToggleGroup();
		for (ToggleButton tool : buttons) {
			tool.setMinWidth(90);
			tool.setToggleGroup(group);
		}

		group.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
			selectionMode = selectionButton.equals(newValue);
		});

		return buttons;
	}

	private List<Button> leftMenuButtons() {
		List<Button> buttons = new ArrayList<>();

		Button deleteButton = new Button("Borrar");
		deleteButton.setOnAction(event -> {
			if (selectedFigure != null) {
				canvasState.deleteFigure(selectedFigure);
				resetSelection();
				redrawCanvas();
			}
		});
		buttons.add(deleteButton);

		Button copyButton = new Button("Copiar Formato");
		copyButton.setOnAction(event -> {
			if (selectedFigure != null) {
				this.format = new Format<>(selectedFigure.getFormat());
				copyMode = true;
			}
		});
		buttons.add(copyButton);

		for (Button btn : buttons) {
			btn.setMinWidth(90);
		}

		return buttons;
	}

	private Slider leftMenuSlider() {
		Slider slider = new Slider(0, 50, 1);
		slider.setShowTickMarks(true);
		slider.setShowTickLabels(true);
		slider.setMajorTickUnit(10);
		slider.setMinorTickCount(1);
		slider.setBlockIncrement(1);
		slider.setSnapToTicks(true);
		slider.setPrefWidth(100);

		slider.valueProperty().addListener((observable, oldValue, newValue) -> {
			this.format.setStrokeSize(newValue.intValue());
			ifSelectedSetFormat(format);
			redrawCanvas();
		});

		return slider;
	}

	ColorPicker[] leftMenuColorPicker() {
		ColorPicker[] colorPicker = new ColorPicker[2];

		colorPicker[0] = new ColorPicker(this.format.getFillColor());
		colorPicker[0].setPrefWidth(100);
		colorPicker[0].setOnAction(event -> {
			this.format.setFillColor(colorPicker[0].getValue());
			ifSelectedSetFormat(format);
			redrawCanvas();
		});

		colorPicker[1] = new ColorPicker(this.format.getStrokeColor());
		colorPicker[1].setPrefWidth(100);
		colorPicker[1].setOnAction(event -> {
			this.format.setStrokeColor(colorPicker[1].getValue());
			ifSelectedSetFormat(format);
			redrawCanvas();
		});

		return colorPicker;
	}

	// #endregion

	// #region Callbacks

	private void mouseDrawFigure(Point startPoint, Point endPoint) {
		if (startPoint == null) {
			return;
		}

		if (endPoint.x() < startPoint.x() || endPoint.y() < startPoint.y()) {
			return;
		}

		Figure<Color> newFigure = figureButtons.createFigure(gc, startPoint, endPoint, z, format);
		if (newFigure != null) {
			canvasState.addFigure(newFigure);
		}

		resetPoint();
		redrawCanvas();
	}

	private void mouseSelection(Point eventPoint) {
		if (selectionMode) {
			selectedFigure = canvasState.getAny(eventPoint);

			String str = "Ninguna figura encontrada";

			if (selectedFigure != null) {
				if (copyMode) {
					selectedFigure.setFormat(format);
					copyMode = false;
				}

				StringBuilder label = new StringBuilder("Se seleccionó: ");
				label.append(selectedFigure.toString());
				str = label.toString();
			}

			setStatus(str);
			redrawCanvas();
		} else {
			resetSelection();
		}
	}

	private void mouseMove(Point eventPoint) {
		StringBuilder label = new StringBuilder();
		for (Figure<?> figure : canvasState.getAll(eventPoint)) {
			label.append(figure.toString()).append(" | ");
		}

		setStatus(label.isEmpty() ? eventPoint.toString() : label.toString());
	}

	private void mouseDrag(Point eventPoint) {
		if (selectionMode && selectedFigure != null) {
			selectedFigure.move(startPoint, eventPoint);
			registerPoint(eventPoint);
			redrawCanvas();
		}
	}

	// #endregion

	// #region Helper methods

	private void redrawCanvas() {
		gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

		for (Figure<Color> figure : canvasState) {
			figure.draw(figure == selectedFigure);
		}
	}

	private Point eventToPoint(MouseEvent event) {
		return new Point(event.getX(), event.getY());
	}

	private void registerPoint(Point point) {
		startPoint = point;
	}

	private void resetPoint() {
		startPoint = null;
	}

	private void resetSelection() {
		selectedFigure = null;
	}

	private void setStatus(String status) {
		statusConsumer.accept(status);
	}

	private void ifSelectedSetFormat(Format<Color> format) {
		if (selectedFigure != null) {
			selectedFigure.setFormat(format);
		}
	}

	// #endregion
}
