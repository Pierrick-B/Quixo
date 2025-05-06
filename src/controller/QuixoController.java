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
import java.sql.SQLOutput;
import java.util.Scanner;

public class QuixoController extends Controller {

    public QuixoController(Model model, View view) {
        super(model, view);
    }

    @Override
    public void stageLoop() {
        update();
        while (!model.isEndStage()) {
            playTurn();
            update();
            //Deuxieme phase

            endOfTurn();
            QuixoStageModel gameStage = (QuixoStageModel) model.getGameStage();
            gameStage.computePartyResult();
            update();
        }
        endGame();
    }

    public boolean isPlayable(int[] coordinates){
        QuixoStageModel gameStage = (QuixoStageModel) model.getGameStage();
        DiceGrid grid = (DiceGrid) gameStage.getGrid();
        grid.setValidCells();
        return grid.canReachCell(coordinates[0], coordinates[1]);
    }

    private void playTurn() {
        Player currentPlayer = model.getCurrentPlayer();
        if (currentPlayer.getType() == Player.HUMAN) {
            analyseAndPlay(currentPlayer);
        } else {
            QuixoDecider decider = new QuixoDecider(model, this);
            ActionPlayer play = new ActionPlayer(model, this, decider, null);
            play.start();
        }
    }

    private void analyseAndPlay(Player currentPlayer) {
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

    public void endOfTurn() {
        model.setNextPlayer();
    }

    public void endGame() {

    }
}
