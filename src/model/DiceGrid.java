package model;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.model.GameElement;
import boardifier.model.GameStageModel;
import boardifier.model.ContainerElement;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import boardifier.model.action.GameAction;
import boardifier.model.animation.AnimationTypes;
import controller.QuixoController;

import java.util.ArrayList;
import java.util.List;
import java.awt.*;

public class DiceGrid extends ContainerElement {

    public DiceGrid(int x, int y, GameStageModel gameStageModel) {
        super("dicegrid", x, y, 5, 5, gameStageModel);
    }

    public void setValidCells() {
        resetReachableCells(false);
        List<Point> valid = computeValidCells();
        if (valid != null) {
            for(Point p : valid) {
                reachableCells[p.x][p.y] = true;
                ((DiceModel) getElement(p.y, p.x)).setJouable(true);
            }
        }
    }
    public List<Point> computeValidCells() {
        List<Point> lst = new ArrayList<>();
        DiceModel.Face faceDice = null;
        for(int y=0; y<5; y++){
            for(int x=0; x<5; x++){
                if(y==0 || x==0 || y==4 || x==4){
                    faceDice = ((DiceModel) getElement(y, x)).getFace();
                    if(faceDice == DiceModel.Face.N || faceDice.ordinal()-1 == getModel().getIdPlayer()){
                        lst.add(new Point(x, y));
                    }
                }
            }
        }
        return lst;
    }


    public List<int[]> possiblePosition(GameElement d, int[] coorDice, boolean colorChange) {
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
        if(colorChange)
            changeColor(true, listPossible);
        return listPossible;
    }

    public void changeColor(boolean bool, List<int[]> list){
        for (int[] coord : list) {
            DiceModel dice = (DiceModel) getElement(coord[1], coord[0]);
            dice.setJouable(bool);
        }
    }

    public ActionList createPushDiceActions(DiceModel dice, int colDice, int rowDice, int colDest, int rowDest, QuixoController controller) {

        ActionList listeActions = new ActionList();

        listeActions.addAll(ActionFactory.generatePutInContainer(controller, controller.getModel(), dice, "dicegrid", rowDest, colDest, AnimationTypes.MOVE_LINEARPROP, 10));

        if (colDice < colDest) {
            for (int i = colDice; i <= colDest - 1; i++) {
                DiceModel diceBoard = (DiceModel) getElement(rowDest, i + 1);
                listeActions.addAll(ActionFactory.generateMoveWithinContainer(controller, controller.getModel(), diceBoard, rowDest, i, AnimationTypes.MOVE_LINEARPROP, 10)) ;
            }
        } else if (colDice > colDest) {
            for (int i = colDice; i >= colDest + 1; i--) {
                DiceModel diceBoard = (DiceModel) getElement(rowDest, i - 1);
                listeActions.addAll(ActionFactory.generateMoveWithinContainer(controller, controller.getModel(), diceBoard, rowDest, i, AnimationTypes.MOVE_LINEARPROP, 10)) ;
            }
        } else if (rowDice < rowDest) {
            for (int i = rowDice; i <= rowDest - 1; i++) {
                DiceModel diceBoard = (DiceModel) getElement(i + 1, colDest);
                listeActions.addAll(ActionFactory.generateMoveWithinContainer(controller, controller.getModel(), diceBoard, i, colDest, AnimationTypes.MOVE_LINEARPROP, 10)) ;
            }
        } else if (rowDice > rowDest) {
            for (int i = rowDice; i >= rowDest + 1; i--) {
                DiceModel diceBoard = (DiceModel) getElement(i - 1, colDest);
                listeActions.addAll(ActionFactory.generateMoveWithinContainer(controller, controller.getModel(), diceBoard, i, colDest, AnimationTypes.MOVE_LINEARPROP, 10)) ;
            }
        } else {
            System.out.println("probleme");
        }

        if (controller.getModel().getIdPlayer() == DiceModel.O_DICE) {
            dice.setFace(DiceModel.Face.O);
        } else if (controller.getModel().getIdPlayer() == DiceModel.X_DICE) {
            dice.setFace(DiceModel.Face.X);
        }

        return listeActions;
    }

    public void pushDice(DiceModel dice, int colDice, int rowDice, int colDest, int rowDest, QuixoController controller) {
        ActionList actions = createPushDiceActions(dice, colDice, rowDice, colDest, rowDest, controller);
        ActionPlayer actionPlayer = new ActionPlayer(controller.getModel(), controller, actions);
        actions.setDoEndOfTurn(true);
        actionPlayer.start();
    }

}