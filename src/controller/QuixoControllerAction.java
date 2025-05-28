package controller;

import boardifier.control.Controller;
import boardifier.control.ControllerAction;
import boardifier.model.Model;
import boardifier.view.View;
import javafx.event.ActionEvent;

public class QuixoControllerAction extends ControllerAction {
    public QuixoControllerAction(Model model, View view, Controller control) {
        super(model, view, control);
    }

    /**
     * Manages actions triggered by Javafx graphical elements
     * such as buttons, checkboxes or menu items
     * @param event
     */
    public void handle(ActionEvent event) {}

}
