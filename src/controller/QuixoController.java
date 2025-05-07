package controller;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.model.*;
import boardifier.model.action.ActionList;
import boardifier.model.action.GameAction;
import boardifier.view.View;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;
import util.ConsoleManager;

import java.io.IOException;
import java.sql.Array;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuixoController extends Controller {

    private int[] coorDice = new int[2];
    QuixoStageModel gameStage;
    DiceGrid grid;
    private boolean isExit=false;

    public QuixoController(Model model, View view) {
        super(model, view);
    }

    @Override
    public void stageLoop() {
        update();
        while (!model.isEndStage()) {
            gameStage = (QuixoStageModel) model.getGameStage();
            grid = (DiceGrid) gameStage.getGrid();

            GameElement dice = playTurn();
            if(this.isExit == false) {
                List<int[]> listPossible = possiblePosition(dice);
                update();
                secondPlayTurn(model.getCurrentPlayer(), listPossible, dice);
                endOfTurn();
                update();
                gameStage.computePartyResult();
            }

        }
        endGame();
    }

    public boolean isPlayable(int[] coordinates) {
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
        coorDice = getUserInput(currentPlayer, " > ", this::isPlayable);
        if(coorDice == null)
            return null;
        DiceModel dice = (DiceModel) grid.getElement(coorDice[1], coorDice[0]);
        ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coorDice[1], coorDice[0]);
        actions.setDoEndOfTurn(true);
        ActionPlayer play = new ActionPlayer(model, this, actions);
        play.start();
        dice.setVisible(false);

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

        int x = coorDice[0];
        int y = coorDice[1];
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
        changeColor(true, listPossible);
        return listPossible;
    }

    public void changeColor(boolean bool, List<int[]> list){
        for (int[] coord : list) {
            DiceModel dice = (DiceModel) grid.getElement(coord[1], coord[0]);
            dice.setJouable(bool);
        }
    }

    public void secondPlayTurn(Player currentPlayer, List<int[]> list, GameElement dice) {
        changeColor(false, list);
        int[] coordinates = getUserInput(currentPlayer, " where > ", coords -> {
            for (int[] tab : list) {
                if (Arrays.equals(tab, coords)) {
                    return true;
                }
            }
            return false;
        });
        pushDice((DiceModel) dice, coordinates[0], coordinates[1]);
    }

    public void pushDice(DiceModel dice, int x, int y) {
        double videX = (dice.getX()-2)/4 ;
        double videY = (dice.getY()-2)/2 ;

        

        ActionList listeActions = new ActionList() ;

        if (videX < x) {
            for (int i = (int)videX; i <= x-1; i++) {
                DiceModel diceBoard = (DiceModel) grid.getElement(y, i+1) ;
                listeActions.addAll(ActionFactory.generatePutInContainer(model, diceBoard, "dicegrid", y, i)) ;
            }
        }
        else if (videX > x) {
            for (int i = (int)videX; i >= x+1; i--) {
                DiceModel diceBoard = (DiceModel) grid.getElement(y, i-1) ;
                listeActions.addAll(ActionFactory.generatePutInContainer(model, diceBoard, "dicegrid", y, i)) ;
            }
        }
        else if (videY < y) {
            for (int i = (int)videY; i <= y-1; i++) {
                DiceModel diceBoard = (DiceModel) grid.getElement(i+1, x) ;
                listeActions.addAll(ActionFactory.generatePutInContainer(model, diceBoard, "dicegrid", i, x)) ;
            }
        }
        else if (videY > y) {
            for (int i = (int)videY; i >= y+1; i--) {
                DiceModel diceBoard = (DiceModel) grid.getElement(i-1, x) ;
                listeActions.addAll(ActionFactory.generatePutInContainer(model, diceBoard, "dicegrid", i, x)) ;
            }
        }
        else {System.out.println("probleme");}

        System.out.println(model.getIdPlayer());

        if (model.getIdPlayer() == DiceModel.O_DICE)
            dice.setFace(DiceModel.Face.O) ;
        else if (model.getIdPlayer() == DiceModel.X_DICE)
            dice.setFace(DiceModel.Face.X) ;

        listeActions.addAll(ActionFactory.generatePutInContainer(model, dice, "dicegrid", y, x)) ;

        ActionPlayer actionPlayer = new ActionPlayer(model, this, listeActions) ;

        
        actionPlayer.start() ;
    }

    public void endOfTurn() {
        model.setNextPlayer();
    }

    private int[] getUserInput(Player currentPlayer, String prompt, InputValidator validator) {
        int[] coordinates = null;
        boolean moveOK = false;

        while (!moveOK) {
            try {
                System.out.print(currentPlayer.getName() + prompt);
                String move = ConsoleManager.consoleIn.readLine();
                if(move.equals("exit")) {
                    this.isExit = true;
                    model.stopStage();
                    endOfTurn();
                    return  coordinates = null;
                } else{
                    coordinates = moveToCoordinates(move);
                    moveOK = validator.isValid(coordinates);
                    if (!moveOK)
                        System.out.println("Illegal move ! Please retry");
                }
            } catch (IOException e) {
                System.out.println("An error occurred while reading input. Please try again.");
            }
        }

        return coordinates;
    }

    private interface InputValidator {
        boolean isValid(int[] coordinates);
    }
}
