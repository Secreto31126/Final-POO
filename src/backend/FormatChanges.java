package backend;

import backend.model.Format;

public enum FormatChanges {

    FILL_COLOR("Fill color change ", (f, form) -> f.getFormat().setFillColor(form.getFillColor())),
    STROKE_COLOR("Stroke color change ", (f, form) -> f.getFormat().setStrokeColor(form.getStrokeColor())),
    STROKE_SIZE("Stroke width change ", (f, form) -> f.getFormat().setStrokeSize(form.getStrokeSize()));

    private final String description;
    private final Formatter<?> formatter;

    private FormatChanges(String description, Formatter<?> formatter) {
        this.description = description;
        this.formatter = formatter;
    }

    public Formatter<?> getFormatter(Figure<?> figure) {
        return formatter;
    }

    @Override
    public String toString() {
        return description;
    }

    @FunctionalInterface
    public interface Formatter<Color> {
        public void format(Figure<Color> figure, Format<Color> format);
    } 

}
