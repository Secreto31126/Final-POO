package frontend;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.ToggleButton;

public class Button extends ToggleButton {
    public Button(String name, EventHandler<ActionEvent> action) {
        this(name);
        setOnAction(action);
    }

    public Button(String name) {
        super(name);
    }
}
