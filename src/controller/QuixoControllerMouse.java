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
    
    // Double-click and preview functionality
    private DiceModel currentlyPreviewedDice = null;
    private int[] currentlyPreviewedCoords = null;
    private long lastClickTime = 0;
    private static final long DOUBLE_CLICK_INTERVAL = 500; // milliseconds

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
                handleDiceSelectionWithPreview(event, elementsAtClick, grid, stageModel);
                break;
            case QuixoStageModel.STATE_SELECTDEST:
                handleDestinationSelection(elementsAtClick, grid, stageModel);
                break;
        }
    }

    /**
     * Handles dice selection with preview and double-click confirmation
     * @param event the mouse event
     * @param elementsAtClick elements under cursor
     * @param grid the game grid
     * @param stageModel the stage model
     */
    private void handleDiceSelectionWithPreview(MouseEvent event, List<GameElement> elementsAtClick, DiceGrid grid, QuixoStageModel stageModel) {
        long currentTime = System.currentTimeMillis();
        boolean isDoubleClick = (currentTime - lastClickTime) < DOUBLE_CLICK_INTERVAL;
        lastClickTime = currentTime;
        
        // Find clicked dice if any
        DiceModel clickedDice = null;
        int[] clickedCoords = null;
        for (GameElement element : elementsAtClick) {
            if (element instanceof DiceModel) {
                clickedDice = (DiceModel) element;
                clickedCoords = findDiceCoordinates(clickedDice, grid);
                break;
            }
        }
          if (clickedDice != null && clickedCoords != null && quixoController.isPlayable(clickedCoords)) {
            // Clicked on a playable dice
            if (isDoubleClick && clickedDice == currentlyPreviewedDice) {
                // Double-click on the currently previewed dice - confirm selection
                confirmDiceSelection(clickedDice, clickedCoords, grid, stageModel);
            } else if (clickedDice == currentlyPreviewedDice) {
                // Single click on already previewed dice - deselect it
                clearDicePreview(stageModel);
                showPlayableDice(stageModel);
                System.out.println("Dice deselected. Select a dice to move.");
            } else {
                // Single click on different dice - show preview
                previewDiceSelection(clickedDice, clickedCoords, grid, stageModel);
            }
        } else {
            // Clicked on empty space or non-playable dice
            if (clickedDice != null && clickedCoords != null) {
                System.out.println("This dice is not playable!");
            }
            clearDicePreview(stageModel);
            showPlayableDice(stageModel);
        }
    }

    /**
     * Shows preview of dice selection and possible destinations
     * @param dice the dice to preview
     * @param coords its coordinates
     * @param grid the game grid
     * @param stageModel the stage model
     */
    private void previewDiceSelection(DiceModel dice, int[] coords, DiceGrid grid, QuixoStageModel stageModel) {
        // Clear any previous preview
        clearDicePreview(stageModel);
        
        // Store the previewed dice
        currentlyPreviewedDice = dice;
        currentlyPreviewedCoords = coords;

        for(DiceModel d : stageModel.getDices()){
            d.setSelect(false);
            d.setDestSelect(false);
            ((DiceLook) view.getElementLook(d)).updateDisplay();
        }
        
        // Highlight the previewed dice
        dice.setSelect(true);
        ((DiceLook) view.getElementLook(dice)).updateDisplay();
        
        // Calculate and highlight possible destinations
        List<int[]> previewDestinations = grid.possiblePosition(dice, coords, false);
        for (int[] destCoord : previewDestinations) {
            DiceModel destDice = (DiceModel) grid.getElement(destCoord[1], destCoord[0]);
            if (destDice != null) {
                destDice.setDestSelect(true);
                ((DiceLook) view.getElementLook(destDice)).updateDisplay();
            }
        }
        
        System.out.println("Dice previewed. Double-click to confirm selection.");
    }
    
    /**
     * Confirms dice selection (on double-click)
     * @param dice the dice to select
     * @param coords its coordinates
     * @param grid the game grid
     * @param stageModel the stage model
     */
    private void confirmDiceSelection(DiceModel dice, int[] coords, DiceGrid grid, QuixoStageModel stageModel) {
        selectedDice = dice;
        selectedDiceCoords = coords;
        
        // Generate selection action via ActionFactory
        ActionList actions = ActionFactory.generatePutInContainer(control, model, dice, "Quixo", coords[1], coords[0]);
        ActionPlayer play = new ActionPlayer(model, quixoController, actions);
        play.start();
        
        // Make dice invisible during selection/movement
        dice.setVisible(false);
          // Calculate possible destinations for actual selection
        validDestinations = grid.possiblePosition(dice, coords, true);
        
        // First, clear all dice highlighting
        for(DiceModel d : stageModel.getDices()){
            d.setJouable(false);
            d.setDestSelect(false);
            d.setSelect(false);
            ((DiceLook) view.getElementLook(d)).updateDisplay();
        }
        
        // Then, highlight only the valid destination dice in green
        for (int[] destCoord : validDestinations) {
            DiceModel destDice = (DiceModel) grid.getElement(destCoord[1], destCoord[0]);
            if (destDice != null) {
                destDice.setJouable(true);
                ((DiceLook) view.getElementLook(destDice)).updateDisplay();
            }
        }
        
        // Clear preview state
        currentlyPreviewedDice = null;
        currentlyPreviewedCoords = null;
        
        // Transition to destination selection state
        stageModel.setState(QuixoStageModel.STATE_SELECTDEST);
        
        System.out.println("Dice selected. Choose a destination.");
    }
      /**
     * Clears dice preview highlighting
     * @param stageModel the stage model
     */
    private void clearDicePreview(QuixoStageModel stageModel) {
        if (currentlyPreviewedDice != null) {
            currentlyPreviewedDice = null;
            currentlyPreviewedCoords = null;
            
            // Reset all dice jouable status
            for(DiceModel d : stageModel.getDices()){
                d.setDestSelect(false);
                d.setSelect(false);
                ((DiceLook) view.getElementLook(d)).updateDisplay();
            }
        }
    }

    /**
     * Shows playable dice at the beginning of turn
     * @param stageModel the stage model
     */
    private void showPlayableDice(QuixoStageModel stageModel) {
        DiceGrid grid = stageModel.getGrid();
        grid.setValidCells();
        for(DiceModel d : stageModel.getDices()) {
            ((DiceLook) view.getElementLook(d)).changePlayable();
        }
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
     * Resets current selection and preview
     */
    private void resetSelection() {
        selectedDice = null;
        selectedDiceCoords = null;
        validDestinations = null;
        currentlyPreviewedDice = null;
        currentlyPreviewedCoords = null;
        lastClickTime = 0;
    }
}
