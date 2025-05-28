package controller;

import boardifier.control.Controller;
import boardifier.control.ControllerMouse;
import boardifier.model.Model;
import boardifier.view.View;
import javafx.scene.input.MouseEvent;

public class QuixoControllerMouse extends ControllerMouse {

    public QuixoControllerMouse(Model model, View view, Controller control) {
        super(model, view, control);
    }

    /**
     * Event handler for mouse events
     * Retrieve mouse click coordinates in the scene
     * and get the list of GameElements containing these coordinates
     * @param event
     */
    public void handle(MouseEvent event) {}
}
