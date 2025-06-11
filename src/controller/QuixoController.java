package controller;

import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.control.Logger;
import boardifier.model.*;
import boardifier.view.View;
import model.DiceModel;
import model.QuixoStageModel;
import model.DiceGrid;
import view.DiceLook;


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

    public void endOfTurn() {
        model.setNextPlayer();
        Player p = model.getCurrentPlayer();
        QuixoStageModel stageModel = (QuixoStageModel) model.getGameStage();
        stageModel.getPlayerName().setText(p.getName());
        if(p.getType() == Player.COMPUTER){
            Logger.debug("COMPUTER PLAYS");
            QuixoDecider1 decider = new QuixoDecider1(model, this);
            ActionPlayer play = new ActionPlayer(model, this, decider, null);
            play.start();
        } else {
            Logger.debug("PLAYER PLAYS");
        }
        if(!stageModel.computePartyResult()){
            for(DiceModel d : stageModel.getDices()){
                d.setJouable(false);
                ((DiceLook) view.getElementLook(d)).updateDisplay();
            }
            grid.setValidCells();
            for(DiceModel d : stageModel.getDices()){
                ((DiceLook) view.getElementLook(d)).changePlayable();
            }
        }
    }

}
