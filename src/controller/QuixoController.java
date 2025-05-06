package controller;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.model.GameElement;
import boardifier.model.GameStageModel;
import boardifier.model.Model;
import boardifier.model.Player;
import boardifier.model.action.ActionList;
import boardifier.model.action.GameAction;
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
            secondPlayTurn(model.getCurrentPlayer(), listPossible, dice);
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
        int[] coordinates = new int[2];
        coordinates[0] = -1; // Valeurs par défaut pour
        coordinates[1] = -1; // gérer les cas d'erreurs

        if (move == null || move.length() != 2) {
            return coordinates; // -> Affichage de : "Illegal move ! Please retry"
        }

        char firstChar = move.charAt(0);
        char secondChar = move.charAt(1);

        if (firstChar >= 'A' && firstChar <= 'E') {
            coordinates[0] = firstChar - 'A';
        } else if (firstChar >= 'a' && firstChar <= 'e') {
            coordinates[0] = firstChar - 'a';
        }

        if (secondChar >= '1' && secondChar <= '5') {
            coordinates[1] = Character.getNumericValue(secondChar) - 1;
        }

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

    public void secondPlayTurn(Player currentPlayer, List<int[]> list, GameElement dice) {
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
        // DiceModel dice = (DiceModel) gameStage.getGrid().getElement(coordinates[1], coordinates[0]);
        System.out.println("execution pushDice");
        pushDice((DiceModel) dice, coordinates[0], coordinates[1]);
    }

    public void pushDice(DiceModel dice, int x, int y) {
        QuixoStageModel gameStage = (QuixoStageModel) model.getGameStage();
        double videX = (dice.getX()-2)/4 ;
        double videY = (dice.getY()-2)/2 ;

        ActionList listeActions = new ActionList() ;

        System.out.println(videX + " " + videY);
        System.out.println(x + " " + y);

        if (videX < x) {
            for (int i = (int)videX; i <= x-1; i++) {
                System.out.println(i + " " + y);
                DiceModel diceBoard = (DiceModel) gameStage.getGrid().getElement(y, i+1) ;
                listeActions.addAll(ActionFactory.generatePutInContainer(model, diceBoard, "dicegrid", y, i)) ;
            }
        }
        else if (videX > x) {
            for (int i = (int)videX; i >= x+1; i--) {
                System.out.println(i + " " + y);
                DiceModel diceBoard = (DiceModel) gameStage.getGrid().getElement(y, i-1) ;
                listeActions.addAll(ActionFactory.generatePutInContainer(model, diceBoard, "dicegrid", y, i)) ;
            }
        }
        else if (videY < y) {
            for (int i = (int)videY; i <= y-1; i++) {
                System.out.println(i + " " + y);
                DiceModel diceBoard = (DiceModel) gameStage.getGrid().getElement(i+1, x) ;
                listeActions.addAll(ActionFactory.generatePutInContainer(model, diceBoard, "dicegrid", i, x)) ;
            }
        }
        else if (videY > y) {
            for (int i = (int)videY; i >= y+1; i--) {
                System.out.println(i + " " + y);
                DiceModel diceBoard = (DiceModel) gameStage.getGrid().getElement(i-1, x) ;
                listeActions.addAll(ActionFactory.generatePutInContainer(model, diceBoard, "dicegrid", i, x)) ;
            }
        }
        else {System.out.println("probleme");}

        if (model.getCurrentPlayer().getType() == DiceModel.O_DICE)
            dice.setFace(DiceModel.Face.O) ;
        else if (model.getCurrentPlayer().getType() == DiceModel.O_DICE)
            dice.setFace(DiceModel.Face.X) ;

        listeActions.addAll(ActionFactory.generatePutInContainer(model, dice, "dicegrid", y, x)) ;

        ActionPlayer actionPlayer = new ActionPlayer(model, this, listeActions) ;

        
        actionPlayer.start() ;
    }

    public void endOfTurn() {
        model.setNextPlayer();
    }

    public void endGame() {

    }
}
