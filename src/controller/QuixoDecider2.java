package controller;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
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

    private boolean debugMode = true;

    private void debugSimulation(DiceGrid grid, Point origin, Point dest, int score) {
        if (!debugMode) return;

        System.out.println(String.format("Move: (%d,%d) → (%d,%d) Score: %d",
                origin.x, origin.y, dest.x, dest.y, score));

        System.out.println("  High score details:");
        printBoardState(grid);
        System.out.println("  Alignment score: " + evaluateAlignments(grid, model.getIdPlayer()) * 10);
        System.out.println("  Strategic score: " + evaluateStrategicControl(grid, model.getIdPlayer()) * 5);
        System.out.println("  Expansion score: " + evaluateExpansion(grid, model.getIdPlayer()) * 3);
        System.out.println("  Threat defense: " + evaluateAdverseThreats(grid, getAdversaire(model.getIdPlayer())) * 30);
    }

    private void printBoardState(DiceGrid grid) {
        System.out.println("  Board state:");
        for (int y = 0; y < 5; y++) {
            System.out.print("  ");
            for (int x = 0; x < 5; x++) {
                DiceModel dice = (DiceModel) grid.getElement(y, x);
                if (dice == null) {
                    System.out.println("LE DE EST NUL");
                } else {
                    char symbol = '.';
                    if (dice.getFace() == DiceModel.Face.X) symbol = 'X';
                    if (dice.getFace() == DiceModel.Face.O) symbol = 'O';
                    System.out.print(symbol + " ");
                }
            }
            System.out.println();
        }
    }

    @Override
    public ActionList decide() {
        QuixoStageModel gameStage;
        gameStage = (QuixoStageModel) model.getGameStage();
        grid = gameStage.getGrid();

        if (moveCount < -1) {
            moveCount++;
            return playRandomMove();
        }

        List<Point> validCells = grid.computeValidCells();
        int meilleurScore = Integer.MIN_VALUE;
        Point[] bestMove = new Point[2];
        Point move;

        for (Point point : validCells) {
            int[] simCoorDice = {point.x, point.y};
            DiceModel dice = (DiceModel) grid.getElement(simCoorDice[1], simCoorDice[0]);
            List<int[]> validPoints = grid.possiblePosition(dice, simCoorDice, false);

            for (int i= 0; i < validPoints.size(); i++) {
                DiceGrid simGrid = copyGrid(grid, gameStage);
                DiceModel simDice = (DiceModel) simGrid.getElement(simCoorDice[1], simCoorDice[0]);
                int[] simCoordDest = validPoints.get(i);
                move = new Point(simCoordDest[0], simCoordDest[1]);

                ActionList simActions = ActionFactory.generatePutInContainer(model, simDice, "Quixo", simCoorDice[1], simCoorDice[0]);
                ActionList simPushActions = simGrid.createPushDiceActions(simDice, simCoorDice[0], simCoorDice[1], simCoordDest[0], simCoordDest[1], (QuixoController) control);
                simActions.addAll(simPushActions);

                System.out.println(point + " | " + Arrays.toString(validPoints.get(i)));
                System.out.println(move);
                printBoardState(simGrid);
                ActionPlayer play = new ActionPlayer(model, control, simActions);
                play.start();
                printBoardState(simGrid);

                int score = evaluate(simGrid, model.getIdPlayer());
                debugSimulation(simGrid, point, move, score);

                if (score > meilleurScore) {
                    meilleurScore = score;
                    System.out.println("MEILLEUR SCORE: " + score);
                    bestMove[0] = new Point(point);
                    bestMove[1] = new Point(move);
                }
            }
        }

        if (bestMove[0] == null || bestMove[1] == null) {
            moveCount++;
            return playRandomMove();
        } else {
            int[] coorDice = {bestMove[0].x, bestMove[0].y};
            DiceModel dice = (DiceModel) grid.getElement(coorDice[1], coorDice[0]);
            ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coorDice[1], coorDice[0]);

            int[] coorDest = {bestMove[1].x, bestMove[1].y};
            ActionList pushActions = grid.createPushDiceActions(dice, coorDice[0], coorDice[1], coorDest[0], coorDest[1], (QuixoController) control);
            actions.addAll(pushActions);
            moveCount++;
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
                if (originalDice == null) {
                    System.out.println("DE DE BASE NUL");
                }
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
        score += evaluateAdverseThreats(simgrid, getAdversaire(playerValue)) * 30;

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

        int accessibleNeutral = 0;
        int accessibleOwn = 0;

        List<Point> validCells = simgrid.computeValidCells();
        for (Point p : validCells) {
            DiceModel dice = (DiceModel) simgrid.getElement(p.y, p.x);
            if (dice.getFace() == DiceModel.Face.N) {
                accessibleNeutral++;
            }
            else if (dice.getFace().ordinal() - 1 == playerValue) {
                accessibleOwn++;
            }
        }

        score += accessibleNeutral * 15;

        score += accessibleOwn * 10;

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
        int emptyCount = counts[1];
        int opponentCount = counts[2];
        int score = 0;

        if (playerCount == 5) {
            score += 1000000000;
        }
        else if (opponentCount == 0) {
            score += playerCount * playerCount * 20;
        } else {
            score += playerCount * playerCount * 15;
        }
        if (playerCount == 4 && emptyCount == 1) {
            score += 10000;
        } else if (playerCount == 4 && opponentCount == 1) {
            score += 7500;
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
            count[0] = playerCount;
            count[1] = emptyCount;
            count[2] = opponentCount;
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
            countFirst[1] = emptyCountFirst;
            countFirst[2] = opponentCountFirst;

            score = countsToScore(countFirst);
            if (score > maxScore)
                maxScore = score;

            countSecond[0] = playerCountSecond;
            countSecond[1] = emptyCountSecond;
            countSecond[2] = opponentCountSecond;

            score = countsToScore(countSecond);
            if (score > maxScore)
                maxScore = score;
        }

        return score;
    }

}
