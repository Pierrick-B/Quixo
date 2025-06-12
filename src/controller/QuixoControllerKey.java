package controller;

import boardifier.control.Controller;
import boardifier.control.ControllerKey;
import boardifier.control.Logger;
import boardifier.model.Model;
import boardifier.model.Player;
import boardifier.view.View;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import model.QuixoStageModel;

/**
 * Keyboard controller for Quixo
 * Handles keyboard shortcuts using Observer pattern
 * Filters events based on model.isCaptureKeyEvent()
 */
public class QuixoControllerKey extends ControllerKey {

    private QuixoController quixoController;

    public QuixoControllerKey(Model model, View view, Controller control) {
        super(model, view, control);
        this.quixoController = (QuixoController) control;
    }

    /**
     * Keyboard event handler
     * Implements useful shortcuts for the game
     * @param event the keyboard event
     */
    @Override
    public void handle(KeyEvent event) {
        // Filtering based on event capture state
        if (!model.isCaptureKeyEvent()) return;
        
        // Debug logging
        Logger.debug("Key pressed: " + event.getCode().toString());
        
        // Check that it's a human player's turn
        Player currentPlayer = model.getCurrentPlayer();
        if (currentPlayer.getType() != Player.HUMAN) return;
        
        QuixoStageModel stageModel = (QuixoStageModel) model.getGameStage();
        
        // Handle different keys
        switch (event.getCode()) {
            case ESCAPE:
                handleEscapeKey(stageModel);
                break;
                
            case H:
                displayHelp();
                break;
                
            case R:
                handleRestartRequest();
                break;
                
            case Q:
                handleQuitRequest();
                break;
                
            case SPACE:
                handleSpaceKey(stageModel);
                break;
                
            default:
                // Other keys ignored
                break;
        }
    }

    /**
     * Handles Escape key to cancel current actions
     */
    private void handleEscapeKey(QuixoStageModel stageModel) {
        if (stageModel.getState() == QuixoStageModel.STATE_SELECTDEST) {
            // Cancel current selection
            stageModel.setState(QuixoStageModel.STATE_SELECTDICE);
            System.out.println("Selection cancelled. Choose a new dice.");
        } else {
            System.out.println("Press 'Q' to quit the game.");
        }
    }

    /**
     * Displays help with available shortcuts
     */
    private void displayHelp() {
        System.out.println("\n=== HELP - Keyboard shortcuts ===");
        System.out.println("H : Display this help");
        System.out.println("ESCAPE : Cancel current selection");
        System.out.println("SPACE : Confirm action (if applicable)");
        System.out.println("R : Propose to restart the game");
        System.out.println("Q : Quit the game");
        System.out.println("==================================\n");
    }

    /**
     * Handles restart request
     */
    private void handleRestartRequest() {
        if (control instanceof QuixoController) {
            QuixoController quixoController = (QuixoController) control;
            if (quixoController.getGameConfig() != null && quixoController.getGameConfig().isConfigured()) {
                System.out.println("Restarting the game...");
                quixoController.restartGame();
            } else {
                System.out.println("No game configuration available to restart.");
            }
        }
    }

    /**
     * Handles quit request
     */
    private void handleQuitRequest() {
        System.out.println("Quitting the game...");
        System.exit(0);
    }

    /**
     * Handles space bar for confirmation
     */
    private void handleSpaceKey(QuixoStageModel stageModel) {
        switch (stageModel.getState()) {
            case QuixoStageModel.STATE_SELECTDICE:
                System.out.println("Click on a dice to select it.");
                break;
                
            case QuixoStageModel.STATE_SELECTDEST:
                System.out.println("Click on a valid destination.");
                break;
                
            default:
                System.out.println("Action not available in current state.");
                break;
        }
    }
}
