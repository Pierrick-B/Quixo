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
    public void handle(KeyEvent event) {        // Filtering based on event capture state
        if (!model.isCaptureKeyEvent()) return;
        
        // Debug logging
        Logger.debug("Key pressed: " + event.getCode().toString());
        
        // Check which key was pressed
        if (event.getCode() == KeyCode.R) {
            // R key should work even during bot turns for restarting
            handleRestartRequest();
            return;
        } else if (event.getCode() == KeyCode.H) {
            // Help can be shown anytime
            displayHelp();
            return;
        }
        
        // For other keys, check that it's a human player's turn
        Player currentPlayer = model.getCurrentPlayer();
        if (currentPlayer.getType() != Player.HUMAN) return;
        
        QuixoStageModel stageModel = (QuixoStageModel) model.getGameStage();
          // Handle other keys
        switch (event.getCode()) {                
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
     * Displays help with available shortcuts
     */
    private void displayHelp() {
        System.out.println("\n=== HELP - Keyboard shortcuts ===");
        System.out.println("H : Display this help");
        System.out.println("SPACE : Display current action needed");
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
                System.out.println("Current action: Select a dice to move.");
                break;
                
            case QuixoStageModel.STATE_SELECTDEST:
                System.out.println("Current action: Select a destination for the dice.");
                break;
                
            default:
                System.out.println("Current action: No action available in current state.");
                break;
        }
    }
}
