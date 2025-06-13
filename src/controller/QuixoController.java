package controller;

import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.control.Decider;
import boardifier.control.Logger;
import boardifier.model.*;
import boardifier.view.View;
import model.DiceModel;
import model.GameConfig;
import model.QuixoStageModel;
import model.DiceGrid;
import view.DiceLook;

import java.util.ArrayList;


/**
 * Main controller for the Quixo game
 * Inherits from Controller and orchestrates user interactions and game logic
 * Follows MVC pattern with separation of concerns
 */
public class QuixoController extends Controller {

    // Attributes for managing game state
    private GameConfig gameConfig;
    private DiceGrid grid;

    public QuixoController(Model model, View view) {
        super(model, view);
        this.gameConfig = new GameConfig();

        // Assembly of sub-controllers
        setControlKey(new QuixoControllerKey(model, view, this));
        setControlMouse(new QuixoControllerMouse(model, view, this));
        setControlAction(new QuixoControllerAction(model, view, this));
    }

    public boolean isPlayable(int[] coordinates) {
        QuixoStageModel gameStage = (QuixoStageModel) model.getGameStage();
        grid = gameStage.getGrid();
        grid.setValidCells();
        return grid.canReachCell(coordinates[0], coordinates[1]);
    }

    public void endOfTurn() {
        Logger.debug("endOfTurn() called");
        
        // Check if game is over first
        QuixoStageModel stageModel = (QuixoStageModel) model.getGameStage();
        ArrayList<ArrayList<DiceModel>> listRowWin = stageModel.computePartyResult();
        if (listRowWin!=null) {
            Logger.debug("Game is over");
            // Game is over - disable all dice
            for(DiceModel d : stageModel.getDices()){
                d.setJouable(false);
                ((DiceLook) view.getElementLook(d)).updateDisplay();
            }
            for(ArrayList<DiceModel> row : listRowWin){
                for(DiceModel d : row){
                    d.setWin(true);
                    ((DiceLook) view.getElementLook(d)).updateDisplay();
                }
            }
            endGame();
            return;
        }

        // Game continues - move to next player
        model.setNextPlayer();
        Player p = model.getCurrentPlayer();
        stageModel.getPlayerName().setText(p.getName());
        
        Logger.debug("Current player: " + p.getName() + " (type: " + (p.getType() == Player.COMPUTER ? "COMPUTER" : "HUMAN") + ")");

        // Use GameConfig to determine bot behavior
        if (p.getType() == Player.COMPUTER) {
            Logger.debug("COMPUTER PLAYS - disabling all dice");            // Disable all dice during bot turn
            for(DiceModel d : stageModel.getDices()){
                d.setJouable(false);
                ((DiceLook) view.getElementLook(d)).updateDisplay();
            }
            
            // Choose bot difficulty based on GameConfig and current player
            Decider decider;
            if (gameConfig.isConfigured()) {
                // Determine bot type based on game mode and current player
                if (gameConfig.getGameMode() == GameConfig.GameMode.PLAYER_VS_HARD ||
                    (gameConfig.getGameMode() == GameConfig.GameMode.BOT_VS_BOT && p.getName().contains("Hard"))) {
                    Logger.debug("Using QuixoDecider2 for hard bot: " + p.getName());
                    decider = new QuixoDecider2(model, this);
                } else {
                    Logger.debug("Using QuixoDecider1 for easy bot: " + p.getName());
                    decider = new QuixoDecider1(model, this);
                }            } else {
                Logger.debug("Using QuixoDecider1 as default");
                decider = new QuixoDecider1(model, this);
            }
            
            // Use QuixoActionPlayer with delay for all bot modes
            // This includes BOT_VS_BOT, PLAYER_VS_EASY, and PLAYER_VS_HARD
            Logger.debug("Using QuixoActionPlayer with delay for mode: " + gameConfig.getGameMode());
            QuixoActionPlayer play = new QuixoActionPlayer(model, this, decider, null);
            play.start();
        } else {
            Logger.debug("PLAYER PLAYS - enabling dice for human player");
            
            // Enable appropriate dice for human player
            for(DiceModel d : stageModel.getDices()){
                d.setJouable(false);
                ((DiceLook) view.getElementLook(d)).updateDisplay();
            }            grid.setValidCells();
            Logger.debug("Valid cells set, now enabling playable dice");
            for(DiceModel d : stageModel.getDices()){
                ((DiceLook) view.getElementLook(d)).changePlayable();
            }
            Logger.debug("Dice enabled for human player");
        }
    }

    /**
     * Setup players based on game configuration
     */
    public void setupPlayersFromConfig() {        if (!gameConfig.isConfigured()) {
            Logger.debug("Game configuration not set, using default");
            return;
        }
        
        // Clear existing players
        model.getPlayers().clear();

        switch (gameConfig.getGameMode()) {
            case PVP:
                model.addHumanPlayer(gameConfig.getPlayer1Name());
                model.addHumanPlayer(gameConfig.getPlayer2Name());
                Logger.debug("PvP mode configured");
                break;

            case PLAYER_VS_EASY:
                model.addHumanPlayer(gameConfig.getPlayer1Name());
                model.addComputerPlayer("Easy Bot");
                Logger.debug("Player vs Easy Bot configured");
                break;

            case PLAYER_VS_HARD:
                model.addHumanPlayer(gameConfig.getPlayer1Name());
                model.addComputerPlayer("Hard Bot");                Logger.debug("Player vs Hard Bot configured");
                break;
                
            case BOT_VS_BOT:
                // Ensure "Easy Bot" is always the first player (X) in bot vs bot mode
                model.addComputerPlayer("Easy Bot");  // 1st player - X
                model.addComputerPlayer("Hard Bot");  // 2nd player - O                Logger.debug("Bot vs Bot configured - 'Easy Bot' plays X, 'Hard Bot' plays O");
                break;
        }
    }
    
    /**
     * Set the game configuration
     */
    public void setGameConfig(GameConfig config) {
        if (config != null && config.isConfigured()) {
            this.gameConfig = config;
            setupPlayersFromConfig();
            Logger.debug("Game configuration set: " + config);
        } else {
            Logger.debug("Invalid game configuration provided");
        }
    }
    
    /**
     * Reset the game configuration to default state
     */
    public void resetGameConfig() {
        this.gameConfig = new GameConfig();
        Logger.debug("Game configuration reset to default");
    }
    
    /**
     * Restart the game with the current configuration
     * This method can be called from menu to restart a game without going back to main menu
     */
    public void restartGame() {
        if (gameConfig != null && gameConfig.isConfigured()) {
            Logger.debug("Restarting game with current config: " + gameConfig);
            
            // Stop current game
            stopGame();
            
            // Setup players again with the same configuration
            setupPlayersFromConfig();
            
            // Start a new game
            try {
                startGame();
                QuixoStageModel stageModel = (QuixoStageModel) model.getGameStage();
                DiceGrid grid = stageModel.getGrid();                // Initialize the dice state
                for(DiceModel d : stageModel.getDices()){
                    d.setJouable(false);
                    ((DiceLook) view.getElementLook(d)).updateDisplay();
                }
                grid.setValidCells();
                
                // Handle game restart based on game mode
                if (gameConfig.getGameMode() == GameConfig.GameMode.BOT_VS_BOT) {
                    // For bot vs bot mode, trigger the first bot move after a short delay
                    // This mimics the behavior when starting a new game
                    new Thread(() -> {
                        try {
                            // Give UI time to render
                            Thread.sleep(500);
                            // Use makeBotPlay to ensure Easy Bot (X) always plays first
                            javafx.application.Platform.runLater(() -> {
                                makeBotPlay();
                            });
                        }
                        catch (InterruptedException e) {
                            Logger.info("Bot initial delay interrupted: " + e.getMessage());
                        }
                    }).start();
                } else {
                    // For human player modes, enable playable dice
                    for(DiceModel d : stageModel.getDices()) {
                        ((DiceLook) view.getElementLook(d)).changePlayable();
                    }
                }
                
                Logger.debug("Game restarted successfully");
            } catch (GameException e) {
                Logger.debug("Error restarting game", e);
            }
        } else {
            Logger.debug("Cannot restart: no valid game configuration");
        }
    }    public GameConfig getGameConfig() {
        return gameConfig;
    }
    
    public Model getModel() {
        return this.model;
    }
    
    /**
     * Make the first bot play in BOT_VS_BOT mode
     * This method is called from QuixoControllerAction when starting a new game in BOT_VS_BOT mode
     * It ensures the grid is properly initialized before the bot makes its first move
     * and that the Easy Bot (X) always plays first
     */
    public void makeBotPlay() {
        Logger.debug("Making first bot play (Easy Bot - X)");
        
        // Ensure we're in the right game mode
        if (gameConfig.getGameMode() != GameConfig.GameMode.BOT_VS_BOT) {
            Logger.debug("Not in BOT_VS_BOT mode, ignoring makeBotPlay call");
            return;
        }
        
        // Get the current stage model and ensure it's properly initialized
        QuixoStageModel stageModel = (QuixoStageModel) model.getGameStage();
        if (stageModel == null) {
            Logger.debug("StageModel is null, cannot make bot play");
            return;
        }
          // Ensure that we're on the first player (Easy Bot)
        // If current player is not the first player, set it to first player
        if (model.getCurrentPlayer() != model.getPlayers().get(0)) {
            Logger.debug("Ensuring the first player (Easy Bot - X) is the current player");
            model.setIdPlayer(0); // Set to first player (index 0)
            // Update the player name displayed
            stageModel.getPlayerName().setText(model.getCurrentPlayer().getName());
        }
        
        // Make sure grid is initialized
        grid = stageModel.getGrid();
        if (grid == null) {
            Logger.debug("Grid is null, cannot make bot play");
            return;
        }
        
        // Initialize the grid's valid cells
        grid.setValidCells();
        
        // Disable all dice during bot turn
        for (DiceModel d : stageModel.getDices()) {
            d.setJouable(false);
            ((DiceLook) view.getElementLook(d)).updateDisplay();
        }
        
        // Always use QuixoDecider1 for first move (Easy Bot)
        Logger.debug("Using QuixoDecider1 for first bot move (Easy Bot - X)");
        QuixoDecider1 decider = new QuixoDecider1(model, this);
        
        // Use QuixoActionPlayer with delay for consistent behavior
        Logger.debug("Starting first bot move with QuixoActionPlayer");
        QuixoActionPlayer play = new QuixoActionPlayer(model, this, decider, null);
        play.start();
    }
}
