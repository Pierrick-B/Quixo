package controller;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.model.GameElement;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import boardifier.control.Controller;
import boardifier.control.Decider;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;

import java.awt.Point;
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
        actions.setDoEndOfTurn(true);
        ActionPlayer play = new ActionPlayer(model, control, actions);
        play.start();

        // phase 2
        List<int[]> validPositions = grid.possiblePosition(dice, coorDice, false);
        int random2 = loto.nextInt(validPositions.size());
        int[] coordDest = validPositions.get(random2);
        System.out.println("Bot prend le dé en [" + coorDice[0] + "," + coorDice[1] +
                "] et le déplace en [" + coordDest[0] + "," + coordDest[1] + "]");

        grid.pushDice((DiceModel) dice, coordDest[0], coordDest[1],(QuixoController) control);

//        ActionList pushActions = grid.createPushDiceActions(dice, coordDest[0], coordDest[1], (QuixoController) control);
//        actions.addAll(pushActions);

        return actions;
    }
}