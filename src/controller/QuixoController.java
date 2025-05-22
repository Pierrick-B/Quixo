package controller;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.model.*;
import boardifier.model.action.ActionList;
import boardifier.view.View;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;
import util.ConsoleManager;
import util.Profiler;

import boardifier.control.Decider;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class QuixoController extends Controller {

    private int[] coorDice = new int[2];
    QuixoStageModel gameStage;
    DiceGrid grid;
    private boolean isExit=false;

    private int actualPlayer=1;
    private int[] botMode;

    public int[] getBotMode(){return botMode;}

    public int getActualPlayer(){return this.actualPlayer;}

    public void nextPlayer(){
        if (this.actualPlayer==2)
            this.actualPlayer=1;
        else
            this.actualPlayer=2;
    }

    public void addBotMode(int[] bot){
        botMode = bot;
    }

    public QuixoController(Model model, View view) {
        super(model, view);
    }

    public Model getModel(){
        return model;
    }

    @Override
    public void stageLoop() {
        update();
        while (!model.isEndStage()) {
            gameStage = (QuixoStageModel) model.getGameStage();
            grid = gameStage.getGrid();

            playTurn();
            nextPlayer();

            if (!this.isExit) {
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

    private void playTurn() {
        Player currentPlayer = model.getCurrentPlayer();

        if (currentPlayer.getType() == Player.HUMAN) {
            GameElement dice = analyseAndPlay(currentPlayer);
            if (!this.isExit) {
                List<int[]> listPossible = grid.possiblePosition(dice, coorDice, true);
                update();
                secondPlayTurn(currentPlayer, listPossible, dice);
            }
        }
        else {
            Decider decider;
            if((this.getBotMode()[0]==0 && (this.getBotMode().length==1 || this.getBotMode().length==2 && getActualPlayer()==1)) || (getActualPlayer()==2 && this.getBotMode().length==2 && this.getBotMode()[1]==0)) {
                decider = new QuixoDecider1(model, this);
            }
            else{
                decider = new QuixoDecider2(model, this);
            }
            ActionList actions = decider.decide();
            ActionPlayer play = new ActionPlayer(model, this, actions);
            play.start();
        }
    }

    private GameElement analyseAndPlay(Player currentPlayer) {
        coorDice = getUserInput(currentPlayer, " > ", this::isPlayable);
        if(coorDice == null)
            return null;
        DiceModel dice = (DiceModel) grid.getElement(coorDice[1], coorDice[0]);
        ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coorDice[1], coorDice[0]);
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


    public void secondPlayTurn(Player currentPlayer, List<int[]> list, GameElement dice) {
        grid.changeColor(false, list);
        int[] coordinates = getUserInput(currentPlayer, " where > ", coords -> {
            for (int[] tab : list) {
                if (Arrays.equals(tab, coords)) {
                    return true;
                }
            }
            return false;
        });
        if (!this.isExit)
            grid.pushDice((DiceModel) dice, coorDice[0], coorDice[1], coordinates[0], coordinates[1],this);
    }


    public void endOfTurn() {
        model.setNextPlayer();
        Player p = model.getCurrentPlayer();
        QuixoStageModel stageModel = (QuixoStageModel) model.getGameStage();
        stageModel.getPlayerName().setText(p.getName());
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
                    return coordinates = null;
                } else {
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
