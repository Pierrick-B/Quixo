package controller;

import boardifier.control.ActionFactory;
import boardifier.control.Controller;
import boardifier.control.Decider;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;

import java.awt.*;
import java.util.Calendar;
import java.util.List;
import java.util.Random;


/**
 * AI decision maker for Quixo game that evaluates potential moves
 * and selects the best option based on various strategic factors
 */
public class QuixoDecider2 extends Decider {

    private DiceGrid grid;
    private static final Random loto = new Random(Calendar.getInstance().getTimeInMillis());
    private static int moveCount = 0;
    // 0 = N, 1 = X, 2 = O

    /**
     * Constructor for the QuixoDecider2 class
     * @param model The game model
     * @param control The game controller
     */
    public QuixoDecider2(Model model, Controller control) {
        super(model, control);
    }

    /**
     * Makes a decision about the next move by evaluating all possible moves
     * and selecting the one with the highest score
     * @return ActionList containing the selected move actions
     */
    @Override
    public ActionList decide() {
        QuixoStageModel gameStage;
        gameStage = (QuixoStageModel) model.getGameStage(); // Get the stageModel
        grid = gameStage.getGrid(); // Get the grid
        if (moveCount < 1) {
            moveCount++;
            return playRandomMove(); // Play random moves for the first turn to avoid repetition and predictability
        }        List<Point> validCells = grid.computeValidCells(); // Retrieve playable dice
        int bestScore = Integer.MIN_VALUE; // Set the score as low as possible
        Point[] bestMove = new Point[2];
        Point move;

        for (Point point : validCells) {
            int[] simCoorDice = {point.x, point.y};
            DiceModel dice = (DiceModel) grid.getElement(simCoorDice[1], simCoorDice[0]);
            List<int[]> validPoints = grid.possiblePosition(dice, simCoorDice, false); // Get the positions where to place the dice taken at the beginning of the game

            for (int i= 0; i < validPoints.size(); i++) {
                int[] simCoordDest = validPoints.get(i); // Get one position to replace the dice
                move = new Point(simCoordDest[0], simCoordDest[1]);
                int[][] simGrid = copySimpleGrid(grid); // Create the simulation grid
                int player;
                if (model.getIdPlayer() == DiceModel.X_DICE) { // Get the right player
                    player = 1;
                } else {
                    player = 2;
                }

                applySimpleMove(simGrid, point.x, point.y, move.x, move.y, player); // Simulate the move

                int score = evaluate(simGrid, model.getIdPlayer()); // Evaluate the move

                if (score > bestScore) { // Keep the best move overall
                    bestScore = score;
                    bestMove[0] = new Point(point);
                    bestMove[1] = new Point(move);
                }
            }
        }

        if (bestMove[0] == null || bestMove[1] == null) {
            moveCount++;
            return playRandomMove(); // To avoid errors with potential null scores
        } else {
            // Play the best move
            int[] coorDice = {bestMove[0].x, bestMove[0].y};
            DiceModel dice = (DiceModel) grid.getElement(coorDice[1], coorDice[0]);
            ActionList actions = ActionFactory.generatePutInContainer(control, model, dice, "Quixo", coorDice[1], coorDice[0]);            int[] coorDest = {bestMove[1].x, bestMove[1].y};
            ActionList pushActions = grid.createPushDiceActions(dice, coorDice[0], coorDice[1], coorDest[0], coorDest[1], (QuixoController) control);
            actions.addAll(pushActions);
            
            // Set doEndOfTurn to true so ActionPlayer will call endOfTurn() after bot plays
            actions.setDoEndOfTurn(true);
            
            moveCount++;
            return actions;
        }
    }

    /**
     * Generates a random valid move to add variety during early gameplay
     * @return ActionList containing the random move actions
     */
    public ActionList playRandomMove() {
        List<Point> validCells = grid.computeValidCells();
        int random1 = loto.nextInt(validCells.size());
        int[] coorDice = {validCells.get(random1).x, validCells.get(random1).y};

        DiceModel dice = (DiceModel) grid.getElement(coorDice[1], coorDice[0]);
        ActionList actions = ActionFactory.generatePutInContainer(control, model, dice, "Quixo", coorDice[1], coorDice[0]);

        List<int[]> allValidPositions = grid.possiblePosition(dice, coorDice, false);
        int random2 = loto.nextInt(allValidPositions.size());
        int[] coordDest = allValidPositions.get(random2);        ActionList pushActions = grid.createPushDiceActions(dice, coorDice[0], coorDice[1], coordDest[0], coordDest[1], (QuixoController) control);
        actions.addAll(pushActions);
        
        // Set doEndOfTurn to true so ActionPlayer will call endOfTurn() after bot plays
        actions.setDoEndOfTurn(true);
        
        return actions;
    }

    /**
     * Creates a simplified integer representation of the game grid
     * Maps dice faces to integers: N->0, X->1, O->2
     * @param grid The original DiceGrid
     * @return A 2D integer array representing the grid
     */
    public int[][] copySimpleGrid(DiceGrid grid) {
        int[][] simple = new int[5][5];
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                DiceModel dice = (DiceModel) grid.getElement(y, x);
                if (dice.getFace() == DiceModel.Face.N) simple[y][x] = 0; // N -> 0
                else if (dice.getFace() == DiceModel.Face.X) simple[y][x] = 1; // X -> 1
                else if (dice.getFace() == DiceModel.Face.O) simple[y][x] = 2; // 0 -> 2
            }
        }
        return simple;
    }

    /**
     * Simulates a move on the simplified grid by pushing dice in the specified direction
     * @param grid The simplified game grid
     * @param xOrig X-coordinate of the original position
     * @param yOrig Y-coordinate of the original position
     * @param xDest X-coordinate of the destination position
     * @param yDest Y-coordinate of the destination position     * @param player The player making the move (1=X, 2=O)
     */
    public void applySimpleMove(int[][] grid, int xOrig, int yOrig, int xDest, int yDest, int player) {
        int val = player;

        // Remove the dice from its original position
        grid[yOrig][xOrig] = 0;

        // Push horizontal
        if (yOrig == yDest && xOrig != xDest) {
            if (xOrig < xDest) {
                // Push right
                for (int x = xOrig; x < xDest; x++) {
                    grid[yOrig][x] = grid[yOrig][x + 1];
                }
            } else {
                // Push left
                for (int x = xOrig; x > xDest; x--) {
                    grid[yOrig][x] = grid[yOrig][x - 1];
                }
            }
            // Place the dice in the destination position
            grid[yDest][xDest] = val;
        }

        // Vertical push
        else if (xOrig == xDest && yOrig != yDest) {
            if (yOrig < yDest) {
                // Push down
                for (int y = yOrig; y < yDest; y++) {
                    grid[y][xOrig] = grid[y + 1][xOrig];
                }
            } else {
                // Push upwards
                for (int y = yOrig; y > yDest; y--) {
                    grid[y][xOrig] = grid[y - 1][xOrig];
                }
            }
            // Place the dice in the destination position
            grid[yDest][xDest] = val;
        }
    }

    /**
     * Evaluates a potential board state and returns a score
     * Higher scores indicate more favorable positions
     * @param simgrid The simplified game grid to evaluate
     * @param playerValue The player's value
     * @return An integer score for the position
     */
    public int evaluate(int[][] simgrid, int playerValue) {
        int score = 0;

        score += evaluateAlignments(simgrid, playerValue) * 6; // Evaluates bot alignments
        score += evaluateStrategicControl(simgrid, playerValue) * 5; // Evaluates edge control
        score += evaluateExpansion(simgrid, playerValue) * 2; // Evaluates the number of possible moves for the next part of the game for the bot
        score += evaluateOpponentThreats(simgrid, getOpponent(playerValue)) * 16; // Evaluates opponent's alignments

        return score;
    }

    /**
     * Evaluates all possible alignments (rows, columns, and diagonals)
     * @param simgrid The simplified game grid
     * @param playerValue The player's value
     * @return Score based on alignments
     */
    public int evaluateAlignments(int[][] simgrid, int playerValue) {
        int score = 0;
        score += evaluateLines(simgrid, playerValue, true); // Rows
        score += evaluateLines(simgrid, playerValue, false); // Columns
        score += evaluateDiagonals(simgrid, playerValue); // Diagonals
        return score;
    }


    /**
     * Evaluates strategic control of the board, especially corners and edges
     * @param simgrid The simplified game grid
     * @param playerValue The player's value
     * @return Score based on strategic position control
     */
    public int evaluateStrategicControl(int[][] simgrid, int playerValue) {
        int score = 0;
        int[][] coinPositions = {{0,0}, {0,4}, {4,0}, {4,4}};
        for (int i = 0; i < coinPositions.length; i++) {
            int x = coinPositions[i][0];
            int y = coinPositions[i][1];
            if (simgrid[y][x] == playerValue + 1) {
                score += 40; // Increases the score if the bot has corners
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

    /**
     * Evaluates a single border cell for strategic value
     * @param grid The simplified game grid
     * @param row The row of the cell
     * @param col The column of the cell
     * @param playerValue The player's value
     * @return Score for the border cell
     */
    public int evaluateBorderCell(int[][] grid, int row, int col, int playerValue) {
        int v = grid[row][col];
        if (v == playerValue + 1)
            return 15; // Increases the score if the bot has edges
        else return 0;
    }


    /**
     * Evaluates potential for future moves by counting accessible neutral and own dice
     * @param simgrid The simplified game grid
     * @param playerValue The player's value
     * @return Score based on potential for expansion
     */
    public int evaluateExpansion(int[][] simgrid, int playerValue) {
        int score = 0;
        int accessibleNeutral = 0;
        int accessibleOwn = 0;
        // Evaluates only playable edge dice
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                if (y == 0 || x == 0 || y == 4 || x == 4) {
                    int v = simgrid[y][x];
                    if (v == 0) accessibleNeutral++;
                    else if (v == playerValue + 1) accessibleOwn++;
                }
            }
        }
        // Gives a better score the more moves you can make for the rest of the game
        score += accessibleNeutral * 15;
        score += accessibleOwn * 10;
        return score;
    }

    /**
     * Evaluates potential threats from the opponent's possible alignments
     * @param simgrid The simplified game grid
     * @param adversaire The opponent's value
     * @return Negative score representing opponent's threats
     */
    public int evaluateOpponentThreats(int[][] simgrid, int adversaire) {
        int threatsScore = 0;
        threatsScore -= evaluateLines(simgrid, adversaire, true); // Rows
        threatsScore -= evaluateLines(simgrid, adversaire, false); // Columns
        threatsScore -= evaluateDiagonals(simgrid, adversaire); // Diagonals
        return threatsScore;
    }


    /**
     * Gets the opponent's player value
     * @param playerValue The current player's value
     * @return The opponent's player value
     */
    public int getOpponent(int playerValue) {
        if (playerValue == DiceModel.O_DICE)
            return DiceModel.X_DICE;
        else if (playerValue == DiceModel.X_DICE)
            return DiceModel.O_DICE;
        else return -1;
    }


    /**
     * Converts piece counts in a line to a score value
     * Prioritizes winning moves and near-winning configurations
     * @param counts Array containing [playerCount, emptyCount, opponentCount]
     * @return Score based on the piece counts
     */
    public int countsToScore(int[] counts) {

        int playerCount = counts[0];
        int emptyCount = counts[1];
        int opponentCount = counts[2];
        int score = 0;

        if (playerCount == 5) {
            score += 10000000; // Winning move above all
        }
        else if (opponentCount == 0) {
            score += playerCount * playerCount * 20; // Line score without opponent's dice
        } else {
            score += playerCount * playerCount * 15; // Line score with opponent's dice
        }
        if (playerCount == 4 && emptyCount == 1) {
            score += 10000; // Prioritize a line of 4 without opponent's dice
        } else if (playerCount == 4 && opponentCount == 1) {
            score += 7500; // Prioritize a line of 4 with opponent's dice
        }

        return score;
    }

    /**
     * Evaluates all rows or columns for potential alignments
     * @param simgrid The simplified game grid
     * @param playerValue The player's value
     * @param isRow True to evaluate rows, false to evaluate columns
     * @return Maximum score from all rows or columns
     */
    public int evaluateLines(int[][] simgrid, int playerValue, boolean isRow) {
        int maxScore = 0;
        for (int i = 0; i < 5; i++) {
            int playerCount = 0;
            int emptyCount = 0;
            int opponentCount = 0;
            for (int j = 0; j < 5; j++) {
                int v;
                if (isRow) {
                    v = simgrid[i][j]; // If it's a row
                } else {
                    v = simgrid[j][i]; // If it's a column
                }
                if (v == playerValue + 1) {
                    playerCount++;
                } else if (v == 0) {
                    emptyCount++;
                } else {
                    opponentCount++;
                }
            }
            int[] count = {playerCount, emptyCount, opponentCount};
            int score = countsToScore(count);
            if (score > maxScore)
                maxScore = score; // Keep the best row or column
        }
        return maxScore;
    }


    /**
     * Evaluates both diagonals for potential alignments
     * @param simgrid The simplified game grid
     * @param playerValue The player's value
     * @return Maximum score from the two diagonals
     */
    public int evaluateDiagonals(int[][] simgrid, int playerValue) {
        int maxScore = 0;
        // Diagonal from top left to bottom right
        int playerCount1 = 0, emptyCount1 = 0, opponentCount1 = 0;
        // Diagonal from top right to bottom left
        int playerCount2 = 0, emptyCount2 = 0, opponentCount2 = 0;
        for (int i = 0; i < 5; i++) {
            int v1 = simgrid[i][i]; // First diagonal
            int v2 = simgrid[i][4 - i]; // Second diagonal
            if (v1 == playerValue + 1)
                playerCount1++;
            else if (v1 == 0)
                emptyCount1++;
            else
                opponentCount1++;
            if (v2 == playerValue + 1)
                playerCount2++;
            else if (v2 == 0)
                emptyCount2++;
            else
                opponentCount2++;
        }
        int[] count1 = {playerCount1, emptyCount1, opponentCount1};
        int[] count2 = {playerCount2, emptyCount2, opponentCount2};
        maxScore = Math.max(countsToScore(count1), countsToScore(count2)); // Keep the best diagonal
        return maxScore;
    }


}


