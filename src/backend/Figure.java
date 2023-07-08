package backend;

import java.util.ArrayList;
import java.util.List;

import backend.model.Format;
import backend.model.Painter;
import backend.model.Point;

public abstract class Figure<Color> {

    private final Painter<Color> painter;
    private final int id;

    private int z;
    private Format<Color> format;
    private boolean visible = false;
    private List<CanonEvent<Figure<Color>>> versions;
    private int index = -1;

    private CanvasState.onUpdate<Color> onUpdate = null;
    private CanvasState.onLayerUpdate<Color> onLayerUpdate = null;

    public Figure(int z, Format<Color> format, Painter<Color> painter) {
        this.z = z;
        setFormat(format, false);
        this.painter = painter;
        this.versions = new ArrayList<>();
        register("Creación de ");
        this.visible = true;
        register("Creación de ");
        this.id = getCount();
    }

    /**
     * Functional interface to create a figure.
     */
    @FunctionalInterface
    public interface FigureFactory {
        <Color> Figure<Color> create(Point startPoint, Point endPoint, int z, Format<Color> format,
                Painter<Color> painter);
    }

    /**
     * Get the layer of the figure.
     * 
     * @return the layer of the figure.
     */
    int getZ() {
        return z;
    }

    void setZ(int z, boolean register) {
        int oldZ = this.z;

        if (oldZ == z) {
            return;
        }

        this.z = z;

        if (register) {
            register("Cambio de capa de ");
        }

        if (onLayerUpdate != null) {
            onLayerUpdate.notify(this, oldZ);
        }
    }

    public void setZ(int z) {
        setZ(z, true);
    }

    /**
     * Get a COPY Format of the figure.
     * 
     * @apiNote Although the format has public setters, this won't affect the figure
     *          itself because it's a copy.
     * 
     * @return the copy of the figure's format.
     */
    public Format<Color> getFormat() {
        return new Format<>(format);
    }

    /**
     * Fully replicate a format.
     * 
     * @param format   the format to copy.
     * @param register whether to register the change.
     */
    void setFormat(Format<Color> format, boolean register) {
        this.format = new Format<>(format);
        if (register) {
            register("Copia de formato a ");
        }
    }

    /**
     * Fully replicate a format.
     * 
     * @param format the format to copy.
     */
    public void setFormat(Format<Color> format) {
        setFormat(format, true);
    }

    public void changeFormat(Format<Color> format, Format.Change change) {
        change.format(this.format, format);
        register(change.toString());
    }

    protected Painter<Color> getPainter() {
        return painter;
    }

    /**
     * Whether the figure should be shown.
     * 
     * @return the visibility status.
     */
    boolean isVisible() {
        return visible;
    }

    void setVisibility(boolean visibility) {
        this.visible = visibility;
    }

    /**
     * Hide the figure.
     */
    public void errase() {
        setVisibility(false);
        register("Borrado de ");
    }

    protected int getID() {
        return id;
    }

    protected abstract int getCount();

    /**
     * Draw the figure.
     * 
     * @param selected indicates whether the figure should be highlighted.
     */
    public abstract void draw(boolean selected);

    /**
     * Move the figure.
     * 
     * @param startPoint the initial position of the figure.
     * @param endPoint   the final position of the figure.
     */
    public void move(Point startPoint, Point endPoint) {
        move(endPoint.diff(startPoint));
    }

    /**
     * Move the figure according to difference.
     * 
     * @param diffPoint a point containing the difference to move.
     */
    protected abstract void move(Point diffPoint);

    /**
     * Check if the figure contains the coordinates (x, y).
     * 
     * @param x the x coordinate of the point to check.
     * @param y the y coordinate of the point to check.
     */
    protected abstract boolean contains(double x, double y);

    /**
     * Check if the figure contains the point.
     * 
     * @param point the point to check.
     */
    protected boolean contains(Point point) {
        return contains(point.x(), point.y());
    }

    private void setTimeTravel(int year) {
        if (year < 0) {
            throw new TimeLineException("backwards");
        }

        if (year >= versions.size()) {
            throw new TimeLineException("forward");
        }

        index = year;
    }

    /**
     * Allows to show older version of the figure.
     */
    public void backward() {
        setTimeTravel(index - 1);
        mimic();
    }

    /**
     * Allows to show newer version of the figure.
     */
    public void forward() {
        setTimeTravel(index + 1);
        mimic();
    }

    String currentCanonEventDescription() {
        return new StringBuilder(versions.get(index).toString()).append(this).toString();
    }

    String nextCanonEventDescription() {
        return new StringBuilder(versions.get(index + 1).toString()).append(this).toString();
    }

    public abstract String withCoordinates();

    /**
     * Set the on update function.
     * 
     * @apiNote The only other class who can call this method is CanvasState.
     * 
     * @param update the function to call when the figure is updated.
     */
    void setOnUpdate(CanvasState.onUpdate<Color> update) {
        this.onUpdate = update;
    }

    /**
     * Set the on layer update function.
     * 
     * @apiNote The only other class who can call this method is CanvasState.
     * 
     * @param update the function to call when the figure's layer is updated.
     */
    void setOnLayerUpdate(CanvasState.onLayerUpdate<Color> update) {
        this.onLayerUpdate = update;
    }

    private void register(String description) {
        CanonEvent<Figure<Color>> event = new CanonEvent<>(this, description);
        this.versions = new ArrayList<>(this.versions.subList(0, ++index));
        this.versions.add(event);
        if (onUpdate != null) {
            onUpdate.notify(this);
        }
    }

    /**
     * Register must be done after a modification, not before.
     */
    private void mimic() {
        versions.get(index).mimic(this);
    }

    private class CanonEvent<T extends Figure<Color>> {

        private final int z;
        private final Format<Color> format;
        private final boolean visible;
        private final String description;

        CanonEvent(T figure, String description) {
            this.z = figure.getZ();
            this.format = figure.getFormat();
            this.visible = figure.isVisible();
            this.description = description;
        }

        void mimic(T figure) {
            figure.setFormat(format, false);
            figure.setZ(z, false);
            figure.setVisibility(visible);
        }

        @Override
        public String toString() {
            return description;
        }

    }

}
