package controller;

import boardifier.control.ActionFactory;
import boardifier.control.Controller;
import boardifier.control.Decider;
import boardifier.model.GameStageModel;
import boardifier.model.Model;
import boardifier.model.Player;
import boardifier.model.action.ActionList;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;

import java.awt.*;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

public class QuixoDecider2 extends Decider {

    private DiceGrid grid;
    private static final Random loto = new Random(Calendar.getInstance().getTimeInMillis());
    private static int moveCount = 0;

    public QuixoDecider2(Model model, Controller control) {
        super(model, control);
    }

    @Override
    public ActionList decide() {
        QuixoStageModel gameStage;
        gameStage = (QuixoStageModel) model.getGameStage();
        grid = gameStage.getGrid();

        /*if (loto.nextInt(5) == 0) {
            return playRandomMove();
        }*/

        if (moveCount < 2) {
            moveCount++;
            return playRandomMove();
        }

        // Le reste du code reste inchangé
        List<Point> validCells = grid.computeValidCells();
        int meilleurScore = Integer.MIN_VALUE;
        Point[] bestMove = new Point[2];
        Point move;

        for (Point point : validCells) {
            DiceGrid simGrid = copyGrid(grid, gameStage);
            int[] simCoorDice = {point.x, point.y};
            DiceModel simDice = (DiceModel) simGrid.getElement(simCoorDice[1], simCoorDice[0]);
            ActionList simActions = ActionFactory.generatePutInContainer(model, simDice, "Quixo", simCoorDice[1], simCoorDice[0]);
            List<int[]> validPoints = simGrid.possiblePosition(simDice, simCoorDice, false);

            for (int i= 0; i < validPoints.size(); i++) {
                DiceGrid simGrid2 = copyGrid(simGrid, gameStage);
                int[] simCoordDest = validPoints.get(i);
                move = new Point(simCoordDest[0], simCoordDest[1]);

                ActionList simPushActions = simGrid2.createPushDiceActions(simDice, simCoorDice[0], simCoorDice[1], simCoordDest[0], simCoordDest[1], (QuixoController) control);
                simActions.addAll(simPushActions);

                int score = evaluate(simGrid2, model.getIdPlayer());

                if (score > meilleurScore) {
                    meilleurScore = score;
                    bestMove[0] = new Point(point);
                    bestMove[1] = new Point(move);
                }
            }
        }

        if (bestMove[0] == null || bestMove[1] == null) {
            return playRandomMove();
        } else {
            int[] coorDice = {bestMove[0].x, bestMove[0].y};
            DiceModel dice = (DiceModel) grid.getElement(coorDice[1], coorDice[0]);
            ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coorDice[1], coorDice[0]);

            int[] coorDest = {bestMove[1].x, bestMove[1].y};
            ActionList pushActions = grid.createPushDiceActions(dice, coorDice[0], coorDice[1], coorDest[0], coorDest[1], (QuixoController) control);
            actions.addAll(pushActions);
            return actions;
        }
    }

    private ActionList playRandomMove() {
        List<Point> validCells = grid.computeValidCells();
        int random1 = loto.nextInt(validCells.size());
        int[] coorDice = {validCells.get(random1).x, validCells.get(random1).y};

        DiceModel dice = (DiceModel) grid.getElement(coorDice[1], coorDice[0]);
        ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coorDice[1], coorDice[0]);

        List<int[]> allValidPositions = grid.possiblePosition(dice, coorDice, false);
        int random2 = loto.nextInt(allValidPositions.size());
        int[] coordDest = allValidPositions.get(random2);

        ActionList pushActions = grid.createPushDiceActions(dice, coorDice[0], coorDice[1], coordDest[0], coordDest[1], (QuixoController) control);
        actions.addAll(pushActions);
        return actions;
    }

    public DiceGrid copyGrid(DiceGrid original, GameStageModel stageModel) {
        DiceGrid copy = new DiceGrid(0, 1, stageModel);
        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                DiceModel originalDice = (DiceModel) original.getElement(row, col);
                DiceModel newDice = new DiceModel(col, row, stageModel);
                newDice.setFace(originalDice.getFace());
                newDice.setJouable(originalDice.isJouable());
                copy.addElement(newDice, row, col);
            }
        }
        return copy;
    }

    private int evaluate(DiceGrid simgrid, int playerValue) {
        int score = 0;

        score += evaluateAlignments(simgrid, playerValue) * 10;
        score += evaluateStrategicControl(simgrid, playerValue) * 5;
        score += evaluateExpansion(simgrid, playerValue) * 3;
        score += evaluateAdverseThreats(simgrid, getAdversaire(playerValue)) * 25;

        return score;
    }

    private int evaluateAlignments(DiceGrid simgrid, int playerValue) {
        int score = 0;

        score += evaluateLines(simgrid, playerValue, true);
        score += evaluateLines(simgrid, playerValue, false);
        score += evaluateDiagonals(simgrid, playerValue);

        return score;
    }

    private int evaluateStrategicControl(DiceGrid simgrid, int playerValue) {
        int score = 0;

        int[][] coinPositions = {{0,0}, {0,4}, {4,0}, {4,4}};
        for (int[] pos : coinPositions) {
            DiceModel dice = (DiceModel) simgrid.getElement(pos[1], pos[0]);
            if (dice.getFace().ordinal() - 1 == playerValue) {
                score += 40;
            }
        }

        for (int i = 1; i < 4; i++) {
            score += evaluateBorderCell(simgrid, 0, i, playerValue);
            score += evaluateBorderCell(simgrid, 4, i, playerValue);
            score += evaluateBorderCell(simgrid, i, 0, playerValue);
            score += evaluateBorderCell(simgrid, i, 4, playerValue);
        }
        return score;
    }

    private int evaluateBorderCell(DiceGrid grid, int row, int col, int playerValue) {
        DiceModel dice = (DiceModel) grid.getElement(row, col);
        if (dice.getFace().ordinal() - 1 == playerValue) {
            return 15;
        } else {
            return 0;
        }
    }

    private int evaluateExpansion(DiceGrid simgrid, int playerValue) {
        int score = 0;
        int opponentValue = getAdversaire(playerValue);

        int accessibleNeutral = 0;
        int accessibleOwn = 0;
        int opponentDice = 0;

        List<Point> validCells = simgrid.computeValidCells();
        for (Point p : validCells) {
            DiceModel dice = (DiceModel) simgrid.getElement(p.y, p.x);
            if (dice.getFace() == DiceModel.Face.N) {
                accessibleNeutral++;
            }
            else if (dice.getFace().ordinal() - 1 == playerValue) {
                accessibleOwn++;
            } else if (dice.getFace().ordinal() - 1 == opponentValue) {
                opponentDice++;
            }
        }

        score += accessibleNeutral * 15;

        score += accessibleOwn * 10;

        if(accessibleOwn < opponentDice)
            score -= opponentDice * 10;

        return score;
    }


    private int evaluateAdverseThreats(DiceGrid simgrid, int adversaire) {
        int threatsScore = 0;

        threatsScore -= evaluateLines(simgrid, adversaire, true);
        threatsScore -= evaluateLines(simgrid, adversaire, false);
        threatsScore -= evaluateDiagonals(simgrid, adversaire);

        return threatsScore;
    }

    private int getAdversaire(int playerValue) {
        if (playerValue == DiceModel.O_DICE) {
            return DiceModel.X_DICE;
        } else if (playerValue == DiceModel.X_DICE) {
            return DiceModel.O_DICE;
        } else {
            return -1;
        }
    }

    private int countsToScore(int[] counts) {

        int playerCount = counts[0];
        int opponentCount = counts[1];
        int emptyCount = counts[2];
        int score = 0;

        if (playerCount == 5) {
            score += 1000000;
        }
        else if (opponentCount == 0) {
            score += playerCount * playerCount * 20;
        }
        if (playerCount == 4 && emptyCount == 1) {
            score += 10000;
        }


        return score;
    }

    private int evaluateLines(DiceGrid simgrid, int playerValue, boolean isRow) {
        int[] count = new int[3];
        int score = 0;
        int maxScore = 0;

        for (int i = 0; i < 5; i++) {
            int playerCount = 0;
            int emptyCount = 0;
            int opponentCount = 0;

            for (int j = 0; j < 5; j++) {
                DiceModel dice;

                if (isRow) {
                    dice = (DiceModel) simgrid.getElement(i, j);
                } else {
                    dice = (DiceModel) simgrid.getElement(j, i);
                }

                DiceModel.Face face = dice.getFace();
                if (face.ordinal() - 1 == playerValue) {
                    playerCount++;
                } else if (face == DiceModel.Face.N) {
                    emptyCount++;
                } else {
                    opponentCount++;
                }
            }
            count[0] += playerCount;
            count[1] += emptyCount;
            count[2] += opponentCount;
            score = countsToScore(count);
            if (score > maxScore)
                maxScore = score;
        }

        return maxScore;
    }

    private int evaluateDiagonals(DiceGrid simgrid, int playerValue) {
        int score = 0;
        int maxScore = 0;
        int[] countFirst = new int[3];
        int[] countSecond = new int[3];

        int playerCountFirst = 0;
        int emptyCountFirst = 0;
        int opponentCountFirst = 0;

        int playerCountSecond = 0;
        int emptyCountSecond = 0;
        int opponentCountSecond = 0;

        for (int i = 0; i < 5; i++) {
            DiceModel diceFirst = (DiceModel) simgrid.getElement(i, i);
            DiceModel.Face faceFirst = diceFirst.getFace();

            if (faceFirst.ordinal() - 1 == playerValue) {
                playerCountFirst++;
            } else if (faceFirst == DiceModel.Face.N) {
                emptyCountFirst++;
            } else {
                opponentCountFirst++;
            }

            DiceModel diceSecond = (DiceModel) simgrid.getElement(i, 4 - i);
            DiceModel.Face faceSecond = diceSecond.getFace();

            if (faceSecond.ordinal() - 1 == playerValue) {
                playerCountSecond++;
            } else if (faceSecond == DiceModel.Face.N) {
                emptyCountSecond++;
            } else {
                opponentCountSecond++;
            }
            countFirst[0] = playerCountFirst;
            countFirst[1] = opponentCountFirst;
            countFirst[2] = emptyCountFirst;

            score = countsToScore(countFirst);
            if (score > maxScore)
                maxScore = score;

            countSecond[0] = playerCountSecond;
            countSecond[1] = opponentCountSecond;
            countSecond[2] = emptyCountSecond;

            score = countsToScore(countSecond);
            if (score > maxScore)
                maxScore = score;
        }

        return score;
    }

}
