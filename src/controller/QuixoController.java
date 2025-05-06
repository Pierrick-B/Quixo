package controller;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.model.GameElement;
import boardifier.model.GameStageModel;
import boardifier.model.Model;
import boardifier.model.Player;
import boardifier.model.action.ActionList;
import boardifier.view.View;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;

import java.io.IOException;
import java.sql.Array;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class QuixoController extends Controller {

    public QuixoController(Model model, View view) {
        super(model, view);
    }

    @Override
    public void stageLoop() {
        update();
        while (!model.isEndStage()) {
            GameElement dice = playTurn();
            List<int[]> listPossible = possiblePosition(dice);
            update();
            secondPlayTurn(model.getCurrentPlayer(), listPossible);
            endOfTurn();
            update();
            QuixoStageModel gameStage = (QuixoStageModel) model.getGameStage();
            gameStage.computePartyResult();
        }
        endGame();
    }

    public boolean isPlayable(int[] coordinates) {
        QuixoStageModel gameStage = (QuixoStageModel) model.getGameStage();
        DiceGrid grid = (DiceGrid) gameStage.getGrid();
        grid.setValidCells();
        return grid.canReachCell(coordinates[0], coordinates[1]);
    }

    private GameElement playTurn() {
        Player currentPlayer = model.getCurrentPlayer();
        GameElement dice = null;
        if (currentPlayer.getType() == Player.HUMAN) {
            dice = analyseAndPlay(currentPlayer);
        } else {
            QuixoDecider decider = new QuixoDecider(model, this);
            ActionPlayer play = new ActionPlayer(model, this, decider, null);
            play.start();
        }
        return dice;
    }

    private GameElement analyseAndPlay(Player currentPlayer) {
        QuixoStageModel gameStage = (QuixoStageModel) model.getGameStage();
        boolean moveOK = false;
        int[] coordinates = null;
        Scanner scanner = new Scanner(System.in);
        while (!moveOK) {
            System.out.print(currentPlayer.getName() + " > ");
            String move = scanner.nextLine();
            coordinates = moveToCoordinates(move);
            moveOK = isPlayable(coordinates);
            if (!moveOK) {
                System.out.println("Illegal move ! Please retry");
            }
        }
        GameElement dice = gameStage.getGrid().getElement(coordinates[1], coordinates[0]);
        ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coordinates[1], coordinates[0]);
        actions.setDoEndOfTurn(true);
        ActionPlayer play = new ActionPlayer(model, this, actions);
        play.start();
        return dice;
    }

    private int[] moveToCoordinates(String move) {

        String[][] tableau = {
                {"A", "1"},
                {"B", "2"},
                {"C", "3"},
                {"D", "4"},
                {"E", "5"}
        };

        int[] coordinates = new int[2];
        coordinates[0] = -1;
        coordinates[1] = -1;

        for (int i = 0; i < tableau.length; i++) {
            if (tableau[i][0].equals(String.valueOf(move.charAt(0)))) {
                coordinates[0] = Integer.parseInt(tableau[i][1]) - 1;
                break;
            }
        }

        coordinates[1] = Character.getNumericValue(move.charAt(1)) - 1;

        return coordinates;
    }

    public List<int[]> possiblePosition(GameElement d) {
        List<int[]> listPossible = new ArrayList<>();
        int x = (int) d.getX() / 4;
        int y = (int) (d.getY() - 1) / 2;
        System.out.println(x + " " + y);
        if (x != 0) {
            listPossible.add(new int[]{0, y});
        }
        if (x != 4) {
            listPossible.add(new int[]{4, y});
        }
        if (y != 0) {
            listPossible.add(new int[]{x, 0});
        }
        if (y != 4) {
            listPossible.add(new int[]{x, 4});
        }
        for (int[] coord : listPossible) {
            System.out.println("x : " + coord[0] + " ; y : " + coord[1]);
        }
        return listPossible;
    }

    public void secondPlayTurn(Player currentPlayer, List<int[]> list) {
        QuixoStageModel gameStage = (QuixoStageModel) model.getGameStage();
        boolean moveOK = false;
        int[] coordinates = null;
        Scanner scanner = new Scanner(System.in);
        do {
            System.out.print(currentPlayer.getName() + " where > ");
            String move = scanner.nextLine();
            coordinates = moveToCoordinates(move);
            for (int[] tab : list) {
                if (Arrays.equals(tab, coordinates)) {
                    moveOK = true;
                }
            }
            if (moveOK == false) {
                System.out.println("Illegal move ! Please retry");
            }
        } while (moveOK != true);
        GameElement dice = gameStage.getGrid().getElement(coordinates[1], coordinates[0]);
        ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coordinates[1], coordinates[0]);
        actions.setDoEndOfTurn(true);
        ActionPlayer play = new ActionPlayer(model, this, actions);
        play.start();
    }

    public void endOfTurn() {
        model.setNextPlayer();
    }

    public void endGame() {

    }
}
