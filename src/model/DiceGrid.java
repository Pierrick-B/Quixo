package model;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.model.GameElement;
import boardifier.model.GameStageModel;
import boardifier.model.ContainerElement;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import controller.QuixoController;

import java.util.ArrayList;
import java.util.List;
import java.awt.*;

public class DiceGrid extends ContainerElement{

    public DiceGrid(int x, int y, GameStageModel gameStageModel) {
        super("dicegrid", x, y, 5, 5, gameStageModel);
    }

    public void setValidCells() {
        resetReachableCells(false);
        List<Point> valid = computeValidCells();
        if (valid != null) {
            for(Point p : valid) {
                reachableCells[p.y][p.x] = true;
            }
        }
    }
    public List<Point> computeValidCells() {
        List<Point> lst = new ArrayList<>();
        DiceModel d = null;
        for(int x=0; x<5; x++){
            for(int y=0; y<5; y++){
                if(x==0 || y==0 || x==4 || y==4){
                    d = (DiceModel) getElement(x, y);
                    if(d.getFace() == DiceModel.Face.N){
                        lst.add(new Point(x, y));
                    }
                    if(d.getFace() == DiceModel.Face.X && getModel().getIdPlayer()==DiceModel.X_DICE){
                        lst.add(new Point(x, y));
                    }
                    if(d.getFace() == DiceModel.Face.O && getModel().getIdPlayer()==DiceModel.O_DICE){
                        lst.add(new Point(x, y));
                    }
                }
            }
        }
        return lst;
    }


    public List<int[]> possiblePosition(GameElement d, int[] coorDice) {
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
            DiceModel dice = (DiceModel) getElement(coord[1], coord[0]);
            dice.setJouable(bool);
        }
    }

    public void pushDice(DiceModel dice, int x, int y, QuixoController controller) {
        double videX = (dice.getX()-2)/4 ;
        double videY = (dice.getY()-2)/2 ;



        ActionList listeActions = new ActionList() ;

        if (videX < x) {
            for (int i = (int)videX; i <= x-1; i++) {
                DiceModel diceBoard = (DiceModel) getElement(y, i+1) ;
                listeActions.addAll(ActionFactory.generateMoveWithinContainer(controller.getModel(), diceBoard, y, i)) ;
                //listeActions.addAll(ActionFactory.generatePutInContainer(controller.getModel(), diceBoard, "dicegrid", y, i)) ;
            }
        }
        else if (videX > x) {
            for (int i = (int)videX; i >= x+1; i--) {
                DiceModel diceBoard = (DiceModel) getElement(y, i-1) ;
                listeActions.addAll(ActionFactory.generateMoveWithinContainer(controller.getModel(), diceBoard, y, i)) ;
                //listeActions.addAll(ActionFactory.generatePutInContainer(controller.getModel(), diceBoard, "dicegrid", y, i)) ;
            }
        }
        else if (videY < y) {
            for (int i = (int)videY; i <= y-1; i++) {
                DiceModel diceBoard = (DiceModel) getElement(i+1, x) ;
                listeActions.addAll(ActionFactory.generateMoveWithinContainer(controller.getModel(), diceBoard, i, x)) ;
                //listeActions.addAll(ActionFactory.generatePutInContainer(controller.getModel(), diceBoard, "dicegrid", i, x)) ;
            }
        }
        else if (videY > y) {
            for (int i = (int)videY; i >= y+1; i--) {
                DiceModel diceBoard = (DiceModel) getElement(i-1, x) ;
                listeActions.addAll(ActionFactory.generateMoveWithinContainer(controller.getModel(), diceBoard, i, x)) ;
                //listeActions.addAll(ActionFactory.generatePutInContainer(controller.getModel(), diceBoard, "dicegrid", i, x)) ;
            }
        }
        else {System.out.println("probleme");}

        System.out.println(controller.getModel().getIdPlayer());

        if (controller.getModel().getIdPlayer() == DiceModel.O_DICE)
            dice.setFace(DiceModel.Face.O) ;
        else if (controller.getModel().getIdPlayer() == DiceModel.X_DICE)
            dice.setFace(DiceModel.Face.X) ;

        listeActions.addAll(ActionFactory.generatePutInContainer(controller.getModel(), dice, "dicegrid", y, x)) ;

        ActionPlayer actionPlayer = new ActionPlayer(controller.getModel(), controller, listeActions) ;


        actionPlayer.start() ;
    }

}