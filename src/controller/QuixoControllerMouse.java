package controller;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.control.ControllerMouse;
import boardifier.model.Coord2D;
import boardifier.model.GameElement;
import boardifier.model.Model;
import boardifier.model.Player;
import boardifier.model.action.ActionList;
import boardifier.view.View;
import javafx.scene.input.MouseEvent;
import model.DiceModel;
import model.DiceGrid;
import model.QuixoStageModel;
import view.DiceLook;
import view.QuixoStageView;

import java.util.Arrays;
import java.util.List;

/**
 * Mouse controller for Quixo
 * Manages mouse click interactions following Observer pattern
 * Implements state machine for piece/destination selection
 */
public class QuixoControllerMouse extends ControllerMouse {

    private QuixoController quixoController;
    private int[] selectedDiceCoords = null;
    private GameElement selectedDice = null;
    private List<int[]> validDestinations = null;

    public QuixoControllerMouse(Model model, View view, Controller control) {
        super(model, view, control);
        this.quixoController = (QuixoController) control;
    }

    /**
     * Main mouse event handler
     * Implements state machine based on QuixoStageModel.STATE_*
     * @param event the mouse event
     */
    @Override
    public void handle(MouseEvent event) {
        if (!model.isCaptureMouseEvent())
            return;
        
        // Check that it's a human player's turn
        Player currentPlayer = model.getCurrentPlayer();
        if (currentPlayer.getType() != Player.HUMAN)
            return;

        // Convert screen coordinates to logical coordinates
        Coord2D clic = new Coord2D(event.getSceneX(), event.getSceneY());
        List<GameElement> elementsAtClick = control.elementsAt(clic);
        
        QuixoStageModel stageModel = (QuixoStageModel) model.getGameStage();
        DiceGrid grid = stageModel.getGrid();
        
        // State machine according to current game state
        switch (stageModel.getState()) {
            case QuixoStageModel.STATE_SELECTDICE:
                handleDiceSelection(elementsAtClick, grid, stageModel);
                break;
            case QuixoStageModel.STATE_SELECTDEST:
                handleDestinationSelection(elementsAtClick, grid, stageModel);
                break;
        }
    }

    /**
     * Handles dice selection (first phase)
     * @param elementsAtClick elements under cursor
     * @param grid the game grid
     * @param stageModel the stage model
     */
    private void handleDiceSelection(List<GameElement> elementsAtClick, DiceGrid grid, QuixoStageModel stageModel) {
        for (GameElement element : elementsAtClick) {
            if (element instanceof DiceModel) {
                for(DiceModel d : stageModel.getDices()){
                    d.setJouable(false);
                    ((DiceLook) view.getElementLook(d)).updateDisplay();
                }
                DiceModel dice = (DiceModel) element;
                
                // Search for dice coordinates in the grid
                int[] coords = findDiceCoordinates(dice, grid);
                if (coords != null && quixoController.isPlayable(coords)) {
                    // Valid dice selection
                    selectDice(dice, coords, grid, stageModel);
                    return;
                } else {
                    System.out.println("This dice is not playable!");
                }
            }
        }
    }

    /**
     * Processes valid dice selection
     * @param dice the selected dice
     * @param coords its coordinates
     * @param grid the grid
     * @param stageModel the stage model
     */
    private void selectDice(DiceModel dice, int[] coords, DiceGrid grid, QuixoStageModel stageModel) {
        selectedDice = dice;
        selectedDiceCoords = coords;
        
        // Generate selection action via ActionFactory
        ActionList actions = ActionFactory.generatePutInContainer(control, model, dice, "Quixo", coords[1], coords[0]);
        ActionPlayer play = new ActionPlayer(model, quixoController, actions);
        play.start();
        
        // Make dice invisible during selection/movement
        dice.setVisible(false);
        
        // Calculate possible destinations
        for(DiceModel d : stageModel.getDices()){
            d.setJouable(false);
            ((DiceLook) view.getElementLook(d)).updateDisplay();
        }
        validDestinations = grid.possiblePosition(dice, coords, true);
        for(DiceModel d : stageModel.getDices()){
            ((DiceLook) view.getElementLook(d)).changePlayable();
        }

        
        // Transition to destination selection state
        stageModel.setState(QuixoStageModel.STATE_SELECTDEST);
        
        System.out.println("Dice selected. Choose a destination.");
    }

    /**
     * Handles destination selection (second phase)
     * @param elementsAtClick elements under cursor
     * @param grid the game grid
     * @param stageModel the stage model
     */
    private void handleDestinationSelection(List<GameElement> elementsAtClick, DiceGrid grid, QuixoStageModel stageModel) {
        // Search for valid position among clicked elements
        for (GameElement element : elementsAtClick) {
            if (element instanceof DiceModel) {
                int[] destCoords = findDiceCoordinates((DiceModel) element, grid);
                
                if (destCoords != null && isValidDestination(destCoords)) {
                    // Execute movement
                    executeMoveToDestination(destCoords, grid, stageModel);
                    return;
                }
            }
        }
        
        System.out.println("Invalid destination! Choose a valid cell.");
    }

    /**
     * Executes movement to selected destination
     * @param destCoords destination coordinates
     * @param grid the grid
     * @param stageModel the stage model
     */
    private void executeMoveToDestination(int[] destCoords, DiceGrid grid, QuixoStageModel stageModel) {
        // Execute movement via grid
        grid.pushDice((DiceModel) selectedDice, selectedDiceCoords[0], selectedDiceCoords[1], destCoords[0], destCoords[1], quixoController);
        
        // Make dice visible again after movement
        if (selectedDice != null) {
            selectedDice.setVisible(true);
        }
        
        // Clean up display of possible positions
        for(DiceModel d : stageModel.getDices()){
            d.setJouable(false);
            ((DiceLook) view.getElementLook(d)).updateDisplay();
        }
        
        // Reset state
        resetSelection();
        stageModel.setState(QuixoStageModel.STATE_SELECTDICE);
    }

    /**
     * Finds coordinates of a dice in the grid
     * @param dice the dice to locate
     * @param grid the game grid
     * @return coordinates [x, y] or null if not found
     */
    private int[] findDiceCoordinates(DiceModel dice, DiceGrid grid) {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (grid.getElement(i, j) == dice) {
                    return new int[]{j, i}; // x, y
                }
            }
        }
        return null;
    }

    /**
     * Checks if a destination is valid
     * @param coords coordinates to check
     * @return true if destination is valid
     */
    private boolean isValidDestination(int[] coords) {
        if (validDestinations == null || coords == null)
            return false;
        
        for (int[] validCoord : validDestinations) {
            if (Arrays.equals(validCoord, coords)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Resets current selection
     */
    private void resetSelection() {
        selectedDice = null;
        selectedDiceCoords = null;
        validDestinations = null;
    }
}
