package model;

import boardifier.model.GameStageModel;
import boardifier.model.ContainerElement;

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

}