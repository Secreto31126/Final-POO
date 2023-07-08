package frontend;

import java.util.Arrays;
import java.util.function.Consumer;

import backend.CanvasState;
import backend.Figure;
import backend.model.*;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class PaintPane extends BorderPane {
	// #region Inner variables

	// BackEnd
	private final CanvasState<Color> canvasState;

	// Canvas y relacionados
	private final Canvas canvas = new Canvas(800, 600);
	private final GraphicsContext gc = canvas.getGraphicsContext2D();
	private final Consumer<String> statusConsumer;
	private Consumer<Boolean> undoConsumer;
	private Consumer<String> undoLabelConsumer;
	private Consumer<Boolean> redoConsumer;
	private Consumer<String> redoLabelConsumer;

	/**
	 * Figure buttons' manager
	 */
	private final FigureButtons figureButtons = new FigureButtons();

	/**
	 * Index manager
	 */
	private final LayerManager indexer = new LayerManager(Arrays.asList(0, 1, 2));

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

		// Set the callbacks
		canvasState.setOnTimeLineUpdate((undo, redo) -> {
			undoConsumer.accept(undo.remaining() == 0);
			undoLabelConsumer.accept(undo.toString());
			redoConsumer.accept(redo.remaining() == 0);
			redoLabelConsumer.accept(redo.toString());
		});

		setLeft(leftMenu());
		setRight(canvas());
		setBottom(bottomMenu());
		setTop(topMenu());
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
		final double MIN_WIDTH = 100;
		VBox menu = new PaneCreator<>(VBox::new, 10, 5, "-fx-background-color: #999", node -> {
			node.setCursor(Cursor.HAND);
		})
				.addToggleGroup((observable, oldValue, newValue) -> {
					// This goes first
					selectionMode = false;
				})
				.addToggleButton("Seleccionar", b -> {
					b.setMinWidth(MIN_WIDTH);
					b.setOnAction(e -> {
						// This goes after
						selectionMode = b.isSelected();
					});
				})
				.addToggleButtons(figureButtons.getButtons(), b -> {
					b.setMinWidth(MIN_WIDTH);
				})
				.endToggleGroup()
				.addButton("Borrar", (node, event) -> {
					if (selectedFigure != null) {
						canvasState.deleteFigure(selectedFigure);
						resetSelection();
						redrawCanvas();
					}
				}, b -> {
					b.setMinWidth(MIN_WIDTH);
				})
				.addButton("Copiar", (node, event) -> {
					if (selectedFigure != null) {
						this.format = selectedFigure.getFormat();
						copyMode = true;
					}
				}, b -> {
					b.setMinWidth(MIN_WIDTH);
				})
				.useLabel("Borde")
				.addSlider(1, 50, 1, (observable, oldValue, newValue) -> {
					// Why don't use the obserbable? Because it breaks the records creator,
					// making the figure think there where thousands of changes.
					// Although it looked cool, it was not the intended behaviour.
				}, s -> {
					s.setOnMouseReleased(e -> {
						this.format.setStrokeSize(s.getValue());
						ifSelectedChangeFormat(format, Format.Change.STROKE_SIZE);
						redrawCanvas();
					});
				})
				.addColorPicker(this.format.getStrokeColor(), (node, event) -> {
					this.format.setStrokeColor(node.getValue());
					ifSelectedChangeFormat(format, Format.Change.STROKE_COLOR);
					redrawCanvas();
				})
				.useLabel("Relleno")
				.addColorPicker(this.format.getFillColor(), (node, event) -> {
					this.format.setFillColor(node.getValue());
					ifSelectedChangeFormat(format, Format.Change.FILL_COLOR);
					redrawCanvas();
				})
				.useLabel("Capa")
				.addChoiceBox(indexer.getAllLayers().stream().toList(), (node, event) -> {
					indexer.setLayer(node.getValue());
					ifSelectedSetIndex(indexer.getLayer());
					redrawCanvas();
				})
				.finish();

		menu.setPrefWidth(100);

		return menu;
	}

	// #endregion

	// #region Bottom Menu

	private HBox bottomMenu() {
		HBox menu = new PaneCreator<>(HBox::new, 10, 5, "-fx-background-color: #999", node -> {
			node.setCursor(Cursor.HAND);
		})
				.addCheckBoxes(indexer.getAllLayers().stream().toList(), true, (b, v, e) -> {
					indexer.toggleLayer(v);
					resetSelection();
					redrawCanvas();
				})
				.finish();

		menu.setAlignment(Pos.CENTER);
		menu.setPrefHeight(30);

		return menu;
	}

	// #endregion

	// #region Top Menu

	private HBox topMenu() {
		final int BUTTON_MIN_WIDTH = 75;
		final String FONT_STYLE = "Monospaced";
		final int FONT_SIZE = 15;

		HBox menu = new PaneCreator<>(HBox::new, 10, 5, "-fx-background-color: #999", node -> {
			node.setCursor(Cursor.HAND);
		})
				.useLabel("(0)", l -> {
					undoLabelConsumer = l::setText;
					l.setFont(Font.font(FONT_STYLE, FONT_SIZE));
				})
				.addButton("Deshacer", (node, event) -> {
					canvasState.backward();
					redrawCanvas();
				}, b -> {
					b.setMinWidth(BUTTON_MIN_WIDTH);
					undoConsumer = b::setDisable;
					undoConsumer.accept(true);
				})
				.addButton("Rehacer", (node, event) -> {
					canvasState.forward();
					redrawCanvas();
				}, b -> {
					b.setMinWidth(BUTTON_MIN_WIDTH);
					redoConsumer = b::setDisable;
					redoConsumer.accept(true);
				})
				.withLabel("(0)", l -> {
					redoLabelConsumer = l::setText;
					l.setFont(Font.font(FONT_STYLE, FONT_SIZE));
				})
				.finish();

		menu.setAlignment(Pos.CENTER);
		menu.setPrefHeight(30);

		return menu;
	}

	// #endregion

	// #region Callbacks

	private void mouseDrawFigure(Point startPoint, Point endPoint) {
		if (startPoint == null) {
			return;
		}
		// The last condition prevents drawing an "empty" figure.
		if (endPoint.x() < startPoint.x() || endPoint.y() < startPoint.y() || startPoint.equals(endPoint)) {
			return;
		}

		Figure<Color> newFigure = figureButtons.createFigure(gc, startPoint, endPoint, indexer.getLayer(), format);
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
				label.append(selectedFigure.withCoordinates());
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
			label.append(figure.withCoordinates()).append(" | ");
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
		canvasState.getFigures(indexer.getActiveIndexes()).forEach(f -> f.draw(f.equals(selectedFigure)));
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

	private void ifSelectedChangeFormat(Format<Color> format, Format.Change change) {
		if (selectedFigure != null) {
			selectedFigure.changeFormat(format, change);
		}
	}

	private void ifSelectedSetIndex(LayerManager.Layer z) {
		if (selectedFigure != null) {
			selectedFigure.setZ(z.i());
		}
	}

	// #endregion
}
