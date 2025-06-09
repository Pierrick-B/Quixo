package controller;

import boardifier.control.Controller;
import boardifier.control.ControllerAction;
import boardifier.model.GameException;
import boardifier.model.Model;
import boardifier.view.View;
import javafx.event.ActionEvent;
import view.QuixoView;

/**
 * Action controller for Quixo
 * Handles button, menu and other JavaFX widget events
 * Follows Command pattern to encapsulate actions
 */
public class QuixoControllerAction extends ControllerAction {

    private QuixoView quixoView;

    public QuixoControllerAction(Model model, View view, Controller control) {
        super(model, view, control);
        quixoView = (QuixoView) view;
        setMenuHandlers();
    }
    
    private void setMenuHandlers() {
        // Handler for "New game"
        quixoView.getMenuStart().setOnAction(e -> {
            try {
                control.startGame();
            } catch (GameException err) {
                System.err.println(err.getMessage());
                System.exit(1);
            }
        });

        // Handler for "Back to intro"
        quixoView.getMenuIntro().setOnAction(e -> {
            control.stopGame();
            quixoView.resetView();
        });

        // Handler for "Quit"
        quixoView.getMenuQuit().setOnAction(e -> {
            System.exit(0);
        });
    }
}
