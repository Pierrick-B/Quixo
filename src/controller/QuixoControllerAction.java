package controller;

import boardifier.control.Controller;
import boardifier.control.ControllerAction;
import boardifier.control.Logger;
import boardifier.model.GameException;
import boardifier.model.Model;
import boardifier.view.View;
import javafx.event.ActionEvent;
import model.DiceGrid;
import model.DiceModel;
import model.GameConfig;
import model.QuixoStageModel;
import view.DiceLook;
import view.QuixoView;
import view.QuixoRootPane;

/**
 * Action controller for Quixo
 * Handles button, menu and other JavaFX widget events
 * Follows Command pattern to encapsulate actions
 */
public class QuixoControllerAction extends ControllerAction {

    private QuixoView quixoView;
    private GameConfig gameConfig;

    public QuixoControllerAction(Model model, View view, Controller control) {
        super(model, view, control);
        quixoView = (QuixoView) view;
        gameConfig = new GameConfig();
        setMenuHandlers();
        setGameMenuHandlers();
    }
      private void setMenuHandlers() {
        // Handler for "New Game"
        quixoView.getMenuNewGame().setOnAction(e -> {
            if (control instanceof QuixoController) {
                ((QuixoController) control).restartGame();
            }
        });        // Handler for "Back to intro"
        quixoView.getMenuIntro().setOnAction(e -> {
            control.stopGame();
            // Ne pas appeler resetView() car cela détruit les gestionnaires d'événements
            // quixoView.resetView();
            resetMenuToInitialState();
        });// Handler for "Quit"
        quixoView.getMenuQuit().setOnAction(e -> {
            System.exit(0);
        });
    }

    /**
     * Setup handlers for main menu game selection buttons
     */
    private void setGameMenuHandlers() {
        QuixoRootPane rootPane = (QuixoRootPane) view.getRootPane();
        
        // Game mode button handlers
        rootPane.getPvpButton().setOnAction(e -> selectGameMode(GameConfig.GameMode.PVP));
        rootPane.getPlayerVsEasyButton().setOnAction(e -> selectGameMode(GameConfig.GameMode.PLAYER_VS_EASY));
        rootPane.getPlayerVsHardButton().setOnAction(e -> selectGameMode(GameConfig.GameMode.PLAYER_VS_HARD));
        rootPane.getEasyVsHardButton().setOnAction(e -> selectGameMode(GameConfig.GameMode.BOT_VS_BOT));
        
        // Start game button handler
        rootPane.getStartGameButton().setOnAction(e -> startGameWithConfig());
    }

    /**
     * Handle game mode selection
     */
    private void selectGameMode(GameConfig.GameMode mode) {
        gameConfig.setGameMode(mode);
        QuixoRootPane rootPane = (QuixoRootPane) view.getRootPane();
        
        // Update UI based on selected mode
        rootPane.updateButtonStyles(mode.toString());
        rootPane.showPlayerFields(gameConfig.requiresPlayer1Name(), gameConfig.requiresPlayer2Name());
        
        Logger.debug("Game mode selected: " + mode);
    }

    /**
     * Start game with current configuration
     */
    private void startGameWithConfig() {
        if (gameConfig.getGameMode() == null) {
            Logger.debug("No game mode selected");
            return;
        }
        
        QuixoRootPane rootPane = (QuixoRootPane) view.getRootPane();
        
        // Collect player names
        if (gameConfig.requiresPlayer1Name()) {
            gameConfig.setPlayer1Name(rootPane.getPlayer1Name());
        }
        if (gameConfig.requiresPlayer2Name()) {
            gameConfig.setPlayer2Name(rootPane.getPlayer2Name());
        }
        
        gameConfig.setConfigured(true);
        
        // Pass configuration to main controller
        if (control instanceof QuixoController) {
            ((QuixoController) control).setGameConfig(gameConfig);
        }
        
        Logger.debug("Starting game with config: " + gameConfig);
          // Start the actual game
        try {
            control.startGame();
            QuixoStageModel stageModel = (QuixoStageModel) model.getGameStage();
            DiceGrid grid = (DiceGrid) stageModel.getGrid();
            for(DiceModel d : stageModel.getDices()){
                d.setJouable(false);
                ((DiceLook) view.getElementLook(d)).updateDisplay();
            }
            grid.setValidCells();
              // Handle different game modes
            switch (gameConfig.getGameMode()) {                case BOT_VS_BOT:
                    // For bot vs bot mode, trigger the first bot move with a small delay
                    // This ensures the board is visible before the first move
                    new Thread(() -> {
                        try {
                            // Give UI time to render
                            Thread.sleep(500);
                            
                            // Simply trigger endOfTurn which will handle both players correctly
                            if (control instanceof QuixoController) {
                                // Note: We don't need to call setNextPlayer() before the first bot plays
                                // The first player in the list (Easy Bot) should play first
                                javafx.application.Platform.runLater(() -> {
                                    QuixoController qController = (QuixoController)control;
                                    // Call this special method to make the first bot play
                                    qController.makeBotPlay();
                                });
                            }
                        }
                        catch (InterruptedException e) {
                            Logger.info("Bot initial delay interrupted: " + e.getMessage());
                        }
                    }).start();
                    break;
                    
                case PLAYER_VS_EASY:
                case PLAYER_VS_HARD:
                    // For human vs bot modes, enable playable dice for the human player
                    for(DiceModel d : stageModel.getDices()) {
                        ((DiceLook) view.getElementLook(d)).changePlayable();
                    }
                    break;
                    
                case PVP:
                default:
                    // For PvP mode, enable playable dice for the first player
                    for(DiceModel d : stageModel.getDices()) {
                        ((DiceLook) view.getElementLook(d)).changePlayable();
                    }
                    break;
            }
        } catch (GameException e) {
            Logger.debug("Error starting game", e);
        }
    }

    /**
     * Reset the menu to its initial state when returning from a game
     * This allows the user to select any game mode and enter player names again
     */
    private void resetMenuToInitialState() {
        // Create a new GameConfig to reset all previous configurations
        gameConfig = new GameConfig();
        
        // Also reset the configuration in the main controller
        if (control instanceof QuixoController) {
            ((QuixoController) control).resetGameConfig();
        }
        
        QuixoRootPane rootPane = (QuixoRootPane) view.getRootPane();
        
        // Return to main menu (this will recreate the display)
        rootPane.returnToMainMenu();
        
        // Reconfigure event handlers since buttons were recreated
        setGameMenuHandlers();
        
        // Reset window size to menu dimensions
        view.getStage().sizeToScene();
        
        Logger.debug("Menu reset to initial state - ready for new game configuration");
    }

    public GameConfig getGameConfig() {
        return gameConfig;
    }
}
