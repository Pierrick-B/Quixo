package controller;

import boardifier.control.ActionFactory;
import boardifier.model.GameElement;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import boardifier.control.Controller;
import boardifier.control.Decider;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

public class QuixoDecider extends Decider {

    private QuixoStageModel gameStage;
    private DiceGrid grid;
    private static final Random loto = new Random(Calendar.getInstance().getTimeInMillis());

    public QuixoDecider(Model model, Controller control) {
        super(model, control);
    }

    @Override
    public ActionList decide() {
        gameStage = (QuixoStageModel) model.getGameStage();
        grid = (DiceGrid) gameStage.getGrid();

        // phase 1
        List<Point> validCells = grid.computeValidCells();
        int random1 = loto.nextInt(validCells.size());
        int[] coorDice = {validCells.get(random1).x, validCells.get(random1).y};

        DiceModel dice = (DiceModel) grid.getElement(coorDice[1], coorDice[0]);

        ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coorDice[1], coorDice[0]);

        // phase 2
        List<int[]> allValidPositions = grid.possiblePosition(dice, coorDice, false);
/*
        List<int[]> validPositions = filterVerticalUpMoves(allValidPositions, coorDice);
*/

        // Filtre temporaire
        /*if (validPositions.isEmpty()) {
            validPositions = allValidPositions;
        }*/

        int random2 = loto.nextInt(allValidPositions.size());
        int[] coordDest = allValidPositions.get(random2);

        ActionList pushActions = grid.createPushDiceActions(dice, coordDest[0], coordDest[1], (QuixoController) control);
        System.out.println("Bot prend le dé en [" + coorDice[0] + "," + coorDice[1] +
                "] et le déplace en [" + coordDest[0] + "," + coordDest[1] + "]");
        actions.addAll(pushActions);

        return actions;
    }

    /*private List<int[]> filterVerticalUpMoves(List<int[]> positions, int[] origCoord) {
        List<int[]> filteredPositions = new ArrayList<>();

        for (int[] pos : positions) {
            if (!(pos[0] == origCoord[0] && pos[1] < origCoord[1])) {
                filteredPositions.add(pos);
            }
        }

        return filteredPositions;
    }*/
}