package backend.model;

import backend.Figure;

/**
 * Class Format represents the style of the figures
 * 
 * @param <Color> The color type
 */
public class Format<Color> {
    // #region Variables

    /**
     * fillColor: Fill color
     */
    private Color fillColor;
    /**
     * strokeColor: Stroke color
     */
    private Color strokeColor;
    /**
     * strokeSize: Stroke size
     */
    private double strokeSize;

    // #endregion

    // #region Constructors

    /**
     * Create a new Format object for the figures
     * 
     * @param fillColor   The fill color of the figure
     * @param strokeColor The border color of the figure
     * @param strokeSize  The border size of the figure
     */
    public Format(Color fillColor, Color strokeColor, double strokeSize) {
        setFill(fillColor);
        setStroke(strokeColor, strokeSize);
    }

    /**
     * Create a new Format object for the figures from another Format object
     * 
     * @param format The format to copy
     */
    public Format(Format<Color> format) {
        this(format.getFillColor(), format.getStrokeColor(), format.getStrokeSize());
    }

    // #endregion

    // #region Fill

    public void setFill(Color color) {
        setFillColor(color);
    }

    /**
     * Get the fill color of the figure
     * 
     * @return The fill color of the figure
     */
    public Color getFillColor() {
        return this.fillColor;
    }

    /**
     * Set the fill color of the figure
     * 
     * @param color The fill color of the figure
     */
    public void setFillColor(Color color) {
        this.fillColor = color;
    }

    // #endregion

    // #region Stroke

    /**
     * Set the border of the figure
     * 
     * @param color The border color of the figure
     * @param size  The border size of the figure
     */
    public void setStroke(Color color, double size) {
        setStrokeColor(color);
        setStrokeSize(size);
    }

    /**
     * Get the border color of the figure
     * 
     * @return The border color of the figure
     */
    public Color getStrokeColor() {
        return this.strokeColor;
    }

    /**
     * Set the border color of the figure
     * 
     * @param stroke The border color of the figure
     */
    public void setStrokeColor(Color stroke) {
        this.strokeColor = stroke;
    }

    /**
     * Get the border size of the figure
     * 
     * @return The border size of the figure
     */
    public double getStrokeSize() {
        return this.strokeSize;
    }

    /**
     * Set the border size of the figure
     * 
     * @param strokeSize The border size of the figure
     */
    public void setStrokeSize(double strokeSize) {
        this.strokeSize = strokeSize;
    }

    // #endregion

    // #region Changes

    // Since this methods are static, it's ok to not use the same Color as the
    // original Format, as long as both Format and Figure have the same Color type,
    // it will work.
    private static <Color> void FILL_COLOR(Figure<Color> fig, Format<Color> form) {
        fig.getFormat().setFillColor(form.getFillColor());
    };

    private static <Color> void STROKE_COLOR(Figure<Color> fig, Format<Color> form) {
        fig.getFormat().setStrokeColor(form.getStrokeColor());
    };

    private static <Color> void STROKE_SIZE(Figure<Color> fig, Format<Color> form) {
        fig.getFormat().setStrokeSize(form.getStrokeSize());
    }

    public enum Change {
        FILL_COLOR("Fill color change ", Format::FILL_COLOR),
        STROKE_COLOR("Stroke color change ", Format::STROKE_COLOR),
        STROKE_SIZE("Stroke width change ", Format::STROKE_SIZE);

        private final String description;
        private final Formatter formatter;

        private Change(String description, Formatter formatter) {
            this.description = description;
            this.formatter = formatter;
        }

        public <Color> void format(Figure<Color> figure, Format<Color> format) {
            formatter.format(figure, format);
        }

        @Override
        public String toString() {
            return description;
        }

        @FunctionalInterface
        public interface Formatter {
            public <Color> void format(Figure<Color> figure, Format<Color> format);
        }
    }

    // #endregion

}
