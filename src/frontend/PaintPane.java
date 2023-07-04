package frontend;

import backend.CanvasState;
import backend.model.*;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class PaintPane extends BorderPane {
	// BackEnd
	private final CanvasState canvasState;

	// Canvas y relacionados
	private final Canvas canvas = new Canvas(800, 600);
	private final GraphicsContext gc = canvas.getGraphicsContext2D();

	private final Color lineColor = Color.BLACK;
	private final Color fillColor = Color.YELLOW;
	private Format<Color> format = new Format<Color>(Color.BLACK, Color.YELLOW, 1);

	// Botones Barra Izquierda
	private final ToggleButton selectionButton = new ToggleButton("Seleccionar");
	private final ToggleButton rectangleButton = new ToggleButton("Rectángulo");
	private final ToggleButton circleButton = new ToggleButton("Círculo");
	private final ToggleButton squareButton = new ToggleButton("Cuadrado");
	private final ToggleButton ellipseButton = new ToggleButton("Elipse");
	private final ToggleButton deleteButton = new ToggleButton("Borrar");

	/**
	 * Punto de inicio de las acciones del mouse
	 */
	private Point startPoint;

	/**
	 * Figura seleccionada
	 */
	private Figure<Color> selectedFigure;

	/**
	 * StatusPane
	 */
	private StatusPane statusPane;

	public PaintPane(CanvasState canvasState, StatusPane statusPane) {
		this.canvasState = canvasState;
		this.statusPane = statusPane;

		ToggleButton[] toolsArr = {
				selectionButton,
				rectangleButton,
				circleButton,
				squareButton,
				ellipseButton,
				deleteButton
		};

		ToggleGroup tools = new ToggleGroup();
		for (ToggleButton tool : toolsArr) {
			tool.setMinWidth(90);
			tool.setToggleGroup(tools);
			tool.setCursor(Cursor.HAND);
		}

		VBox buttonsBox = new VBox(10);
		buttonsBox.getChildren().addAll(toolsArr);
		buttonsBox.setPadding(new Insets(5));
		buttonsBox.setStyle("-fx-background-color: #999");
		buttonsBox.setPrefWidth(100);
		gc.setLineWidth(1);

		canvas.setOnMousePressed(event -> {
			startPoint = new Point(event.getX(), event.getY());
		});

		canvas.setOnMouseReleased(event -> {
			Point endPoint = new Point(event.getX(), event.getY());

			if (startPoint == null) {
				return;
			}

			if (endPoint.x() < startPoint.x() || endPoint.y() < startPoint.y()) {
				return;
			}

			Painter<Color> rectPainter = (x, y, w, h, f, s) -> {
				setBrush(f, s);
				gc.fillRect(x, y, w, h);
				gc.strokeRect(x, y, w, h);
			};

			Painter<Color> ovalPainter = (x, y, w, h, f, s) -> {
				setBrush(f, s);
				gc.fillOval(x, y, w, h);
				gc.strokeOval(x, y, w, h);
			};

			Figure<Color> newFigure = null;
			if (rectangleButton.isSelected()) {
				newFigure = new Rectangle<>(startPoint, endPoint, format, rectPainter);
			} else if (squareButton.isSelected()) {
				newFigure = new Square<>(startPoint, endPoint, format, rectPainter);
			} else if (ellipseButton.isSelected()) {
				newFigure = new Ellipse<>(startPoint, endPoint, format, ovalPainter);
			} else if (circleButton.isSelected()) {
				newFigure = new Circle<>(startPoint, endPoint, format, ovalPainter);
			} else {
				return;
			}

			canvasState.addFigure(newFigure);
			startPoint = null;
			redrawCanvas();
		});

		canvas.setOnMouseMoved(event -> {
			Point eventPoint = new Point(event.getX(), event.getY());
			boolean found = false;

			StringBuilder label = new StringBuilder();
			for (Figure<?> figure : canvasState.figures()) {
				if (found = figure.contains(eventPoint)) {
					label.append(figure.toString());
				}
			}

			statusPane.updateStatus(found ? label.toString() : eventPoint.toString());
		});

		canvas.setOnMouseClicked(event -> {
			if (selectionButton.isSelected()) {
				Point eventPoint = new Point(event.getX(), event.getY());
				boolean found = false;

				StringBuilder label = new StringBuilder("Se seleccionó: ");
				for (Figure<Color> figure : canvasState.figures()) {
					if (figure.contains(eventPoint)) {
						found = true;
						selectedFigure = figure;
						label.append(figure.toString());
					}
				}

				if (found) {
					statusPane.updateStatus(label.toString());
				} else {
					selectedFigure = null;
					statusPane.updateStatus("Ninguna figura encontrada");
				}

				redrawCanvas();
			}
		});

		canvas.setOnMouseDragged(event -> {
			if (selectionButton.isSelected()) {
				Point eventPoint = new Point(event.getX(), event.getY());
				selectedFigure.move(startPoint, eventPoint);
				redrawCanvas();
			}
		});

		deleteButton.setOnAction(event -> {
			if (selectedFigure != null) {
				canvasState.deleteFigure(selectedFigure);
				selectedFigure = null;
				redrawCanvas();
			}
		});

		setLeft(buttonsBox);
		setRight(canvas);
	}

	private void redrawCanvas() {
		gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

		for (Figure figure : canvasState.figures()) {
			figure.draw(figure == selectedFigure);
		}
	}

	private void setBrush(Format<Color> format, boolean selected) {
		gc.setFill(format.getFillColor());
		gc.setStroke(selected ? Color.RED : format.getStrokeColor());
		gc.setLineWidth(format.getStrokeSize());
	}
}
