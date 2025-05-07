package controller;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.control.Decider;
import boardifier.model.GameElement;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;

import java.awt.*;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

public class QuixoDecider extends Decider {

    QuixoStageModel gameStage;
    DiceGrid grid;
    GameElement dice;

    private static final Random loto = new Random(Calendar.getInstance().getTimeInMillis());

    public QuixoDecider(Model model, Controller control, GameElement dice) {
        super(model, control);
        this.dice=dice;
    }

    public Model getModel(){
        return model;
    }

    @Override
    public ActionList decide() {

        QuixoStageModel stage=(QuixoStageModel) model.getGameStage();

        // take the face the computer play with
        DiceModel.Face face= DiceModel.Face.X;
        if (model.getIdPlayer()==1){
            face= DiceModel.Face.O;
        }

        gameStage = (QuixoStageModel) model.getGameStage();
        grid = (DiceGrid) gameStage.getGrid();

        // phase 1
        List<Point> validCells=stage.getGrid().computeValidCells();

        // choix d'un id random des dés valides et coordonnées de celui ci
        int random1 = loto.nextInt(validCells.size());
        int[] coorDice ={validCells.get(random1).x,validCells.get(random1).y};
        dice = (DiceModel) grid.getElement(coorDice[1], coorDice[0]);
        ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coorDice[1], coorDice[0]);
        actions.setDoEndOfTurn(true);
        dice.setVisible(false);

        // phase 2
        List<int[]> validCells2=grid.possiblePosition(dice, coorDice);

        grid.changeColor(true,validCells2);

        // choix d'un id random des dés valides et coordonnées de celui ci
        int random2 = loto.nextInt(validCells2.size());
        int[] coordDice2={validCells2.get(random2)[0],validCells2.get(random2)[1]};

        grid.pushDice((DiceModel) dice, coordDice2[0],coordDice2[1], (QuixoController) control);

        return null;
    }
}
