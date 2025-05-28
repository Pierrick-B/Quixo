package controller;

import boardifier.control.Controller;
import boardifier.control.ControllerKey;
import boardifier.model.Model;
import boardifier.view.View;
import javafx.scene.input.KeyEvent;

public class QuixoControllerKey extends ControllerKey {

    public QuixoControllerKey(Model model, View view, Controller control) {
        super(model, view, control);
    }

    /**
     * Event handler for keyboard events
     * @param event
     */
    public void handle(KeyEvent event) {}
}
