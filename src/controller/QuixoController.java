package controller;

import boardifier.control.Controller;
import boardifier.model.*;
import boardifier.view.View;
import model.QuixoStageModel;
import model.DiceGrid;



/**
 * Main controller for the Quixo game
 * Inherits from Controller and orchestrates user interactions and game logic
 * Follows MVC pattern with separation of concerns
 */
public class QuixoController extends Controller {

    // Attributes for managing game state
    private QuixoStageModel gameStage;
    private int[] botMode;
    DiceGrid grid;

    // Specialized controllers
    private QuixoControllerKey controllerKey;
    private QuixoControllerMouse controllerMouse;
    private QuixoControllerAction controllerAction;

    public QuixoController(Model model, View view) {
        super(model, view);
        // Assembly of sub-controllers
        setControlKey(new QuixoControllerKey(model, view, this));
        setControlMouse(new QuixoControllerMouse(model, view, this));
        setControlAction(new QuixoControllerAction(model, view, this));
    }

    // Getters for data access
    public int[] getBotMode() { return botMode; }
    public Model getModel() { return model; }

    /**
     * Adds bot configuration
     * @param bot array defining bot types for each player
     */
    public void addBotMode(int[] bot) {
        this.botMode = bot;
    }

    // Getters for specialized controllers
    public QuixoControllerKey getControllerKey() { return controllerKey; }
    public QuixoControllerMouse getControllerMouse() { return controllerMouse; }
    public QuixoControllerAction getControllerAction() { return controllerAction; }

    public boolean isPlayable(int[] coordinates) {
        gameStage = (QuixoStageModel) model.getGameStage();
        grid = gameStage.getGrid();
        grid.setValidCells();
        return grid.canReachCell(coordinates[0], coordinates[1]);
    }

}
