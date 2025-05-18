package controller;

import boardifier.control.ActionFactory;
import boardifier.control.Controller;
import boardifier.control.Decider;
import boardifier.model.Model;
import boardifier.model.Player;
import boardifier.model.action.ActionList;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;

import java.awt.*;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

public class QuixoDecider2 extends Decider {

    private QuixoStageModel gameStage;
    private DiceGrid grid;
    private static final Random loto = new Random(Calendar.getInstance().getTimeInMillis());

    public QuixoDecider2(Model model, Controller control) {
        super(model, control);
    }

    @Override
    public ActionList decide() {
        gameStage = (QuixoStageModel) model.getGameStage();
        grid = gameStage.getGrid();

        List<Point> validCells = grid.computeValidCells();

        int meilleurScore = Integer.MIN_VALUE;
        Point bestMove;

        for (Point point : validCells) {
            DiceGrid simGrid = grid.clone();
            int[] coorDice = {point.x, point.y};
            DiceModel dice = (DiceModel) simGrid.getElement(coorDice[1], coorDice[0]);
            ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coorDice[1], coorDice[0]);
            List<int[]> validPoints = simGrid.possiblePosition(dice, coorDice, false);

            for (int i= 0; i < validPoints.size(); i++) {

                int[] coordDest = validPoints.get(i);

                ActionList pushActions = simGrid.createPushDiceActions(dice, coorDice[0], coorDice[1], coordDest[0], coordDest[1], (QuixoController) control);
                actions.addAll(pushActions);

                int score = evaluer(simGrid, model.getCurrentPlayer());

                if (score > meilleurScore) {
                    meilleurScore = score;
                    bestMove = move;
                }
            }
        }

        return actions;
    }

    private int evaluer(DiceGrid grid, Player player) {
        int score = 0;

        score += evaluerAlignements(grid, player);
        score += evaluerControleStrategique(grid, player);
        score += evaluerMobilite(grid, player);
        score -= evaluerMenacesAdverses(grid, getAdversaire(player));

        return score;
    }

    private int getAdversaire(Player player) {
        if (model.getIdPlayer() == DiceModel.O_DICE) {
            return DiceModel.X_DICE;
        } else if (model.getIdPlayer() == DiceModel.X_DICE) {
            return DiceModel.O_DICE;
        } else {
            return -1;
        }
    }

}
