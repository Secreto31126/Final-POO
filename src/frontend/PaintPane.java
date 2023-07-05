package frontend;

import java.util.ArrayList;
import java.util.List;

import backend.CanvasState;
import backend.model.*;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class PaintPane extends BorderPane {
	// BackEnd
	private final CanvasState<Color> canvasState;

	// Canvas y relacionados
	private final Canvas canvas = new Canvas(800, 600);
	private final GraphicsContext gc = canvas.getGraphicsContext2D();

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

	/**
	 * Create a new PaintPane.
	 * 
	 * @param canvasState The canvas state manager.
	 * @param statusPane  The status pane, used to send string updates.
	 */
	public PaintPane(CanvasState<Color> canvasState, StatusPane statusPane) {
		this.canvasState = canvasState;

		setLeft(leftMenu());
		setRight(canvas(statusPane));
		setBottom(null);
		setTop(null);
	}

	// #region Canvas

	private Canvas canvas(StatusPane statusPane) {
		canvas.setOnMousePressed(event -> {
			startPoint = eventToPoint(event);
		});

		canvas.setOnMouseReleased(event -> {
			mouseDrawFigure(startPoint, eventToPoint(event));
		});

		canvas.setOnMouseClicked(event -> {
			mouseSelection(eventToPoint(event), statusPane);
		});

		canvas.setOnMouseMoved(event -> {
			mouseMove(eventToPoint(event), statusPane);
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
		Slider slider = leftMenuSlider();

		VBox buttonsBox = new VBox(10);
		buttonsBox.getChildren().addAll(toggleButtons);
		buttonsBox.getChildren().add(slider);
		buttonsBox.setPadding(new Insets(5));
		buttonsBox.setStyle("-fx-background-color: #999");
		buttonsBox.setPrefWidth(100);

		return buttonsBox;
	}

	private List<ToggleButton> leftMenuToggleButtons() {
		List<ToggleButton> buttons = new ArrayList<>();

		ToggleButton selectionButton = new Button("Seleccionar");
		buttons.add(selectionButton);

		buttons.addAll(figureButtons.getButtons());

		buttons.add(new Button("Borrar", event -> {
			if (selectedFigure != null) {
				canvasState.deleteFigure(selectedFigure);
				selectedFigure = null;
				redrawCanvas();
			}
		}));

		buttons.add(new Button("Copiar Formato", event -> {
			if (selectedFigure != null) {
				this.format = new Format<>(selectedFigure.getFormat());
			}
		}));

		ToggleGroup group = new ToggleGroup();
		for (ToggleButton tool : buttons) {
			tool.setMinWidth(90);
			tool.setToggleGroup(group);
			tool.setCursor(Cursor.HAND);
		}

		group.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
			selectionMode = selectionButton.equals(newValue);
		});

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
			redrawCanvas();
		});

		return slider;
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

		startPoint = null;
		redrawCanvas();
	}

	private void mouseSelection(Point eventPoint, StatusPane statusPane) {
		if (selectionMode) {
			selectedFigure = canvasState.getAny(eventPoint);

			String str = "Ninguna figura encontrada";

			if (selectedFigure != null) {
				StringBuilder label = new StringBuilder("Se seleccionó: ");
				label.append(selectedFigure.toString());
				str = label.toString();
			}

			statusPane.updateStatus(str);
			redrawCanvas();
		} else {
			selectedFigure = null;
		}
	}

	private void mouseMove(Point eventPoint, StatusPane statusPane) {
		StringBuilder label = new StringBuilder();
		for (Figure<?> figure : canvasState.getAll(eventPoint)) {
			label.append(figure.toString()).append(" | ");
		}

		statusPane.updateStatus(label.isEmpty() ? eventPoint.toString() : label.toString());
	}

	private void mouseDrag(Point eventPoint) {
		if (selectedFigure != null) {
			selectedFigure.move(startPoint, eventPoint);
			startPoint = eventPoint;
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

	// #endregion
}
