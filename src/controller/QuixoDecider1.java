package controller;

import boardifier.control.ActionFactory;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import boardifier.control.Controller;
import boardifier.control.Decider;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

public class QuixoDecider1 extends Decider {

    private QuixoStageModel gameStage;
    private DiceGrid grid;
    private static final Random loto = new Random(Calendar.getInstance().getTimeInMillis());

    public QuixoDecider1(Model model, Controller control) {
        super(model, control);
    }

    @Override
    public ActionList decide() {
        gameStage = (QuixoStageModel) model.getGameStage();
        grid = gameStage.getGrid();
        int p1X = 0;
        int p1Y = 0;
        int p2X = 0;
        int p2Y = 0;
        boolean stratOn = false;
        // phase 1
        List<Point> validCells = grid.computeValidCells();
        List<List<int[]>> alignmentFound = searchOpponentAlignment();

        if(alignmentFound.size() > 0) {
            int[] coordPutDice = findPutDice(alignmentFound, validCells);
            p1X = coordPutDice[0];
            p1Y = coordPutDice[1];
            stratOn = true;
        }else{
            int random1 = loto.nextInt(validCells.size());
            p1X = validCells.get(random1).x;
            p1Y = validCells.get(random1).y;
        }


        int[] coorDice = {p1X, p1Y};
        DiceModel dice = (DiceModel) grid.getElement(coorDice[1], coorDice[0]);
        ActionList actions = ActionFactory.generatePutInContainer(control, model, dice, "Quixo", coorDice[1], coorDice[0]);

        // phase 2
        List<int[]> allValidPositions = grid.possiblePosition(dice, coorDice, false);

        if(stratOn) {
            int[] coordPushDice = findPushDice(alignmentFound, allValidPositions, coorDice);
            p2X = coordPushDice[0];
            p2Y = coordPushDice[1];
        }else{
            int random2 = loto.nextInt(allValidPositions.size());
            p2X = allValidPositions.get(random2)[0];
            p2Y = allValidPositions.get(random2)[1];
        }        int[] coordDest = {p2X, p2Y};
        ActionList pushActions = grid.createPushDiceActions(dice, coorDice[0], coorDice[1], coordDest[0], coordDest[1], (QuixoController) control);
        actions.addAll(pushActions);

        // Set doEndOfTurn to true so ActionPlayer will call endOfTurn() after bot plays
        actions.setDoEndOfTurn(true);

        return actions;
    }

    private List<List<int[]>> searchOpponentAlignment(){
        List<List<int[]>> alignmentFound = new ArrayList<>();

        List<int[]> diagonal1= new ArrayList<>();
        List<int[]> diagonal2 = new ArrayList<>();

        for (int i=0; i<5; i++){
            diagonal1.add(new int[]{i, i, ((DiceModel)grid.getElement(i, i)).getFace().ordinal()});
            diagonal2.add(new int[]{i, 4-i, ((DiceModel)grid.getElement(i, 4-i)).getFace().ordinal()});

            List<int[]> listrow = new ArrayList<>();
            List<int[]>listcol = new ArrayList<>();
            //row
            for (int j = 0; j<5; j++){
                listrow.add(new int[]{i, j, ((DiceModel) grid.getElement(i, j)).getFace().ordinal()});
                listcol.add(new int[]{j, i, ((DiceModel) grid.getElement(j, i)).getFace().ordinal()});
            }
            if (checkAlignment(listrow)>=3) {
                alignmentFound.add(listrow);
            }
            if (checkAlignment(listcol)>=3) {
                alignmentFound.add(listcol);
            }
        }

        //diagonals
        if (checkAlignment(diagonal1)==4)
            alignmentFound.add(diagonal1);
        if (checkAlignment(diagonal2)==4)
            alignmentFound.add(diagonal2);
        return alignmentFound;
    }

    public int checkAlignment(List<int[]> row){
        int counter = 0;
        int idPlayer = 1 - model.getIdPlayer();
        for(int[] d : row){
            if(d[2]-1 == idPlayer){
                counter++;
            }
        }
        return counter;
    }

    public int[] findPutDice(List<List<int[]>> alignmentFound, List<Point> validCells){
        int idPlayer = 1 - model.getIdPlayer();
        List<int[]> listCoord = new ArrayList<>();
        for (List<int[]> row : alignmentFound) {
            for(int[] d : row){
                for(Point p : validCells){
                    if(isCol(row)){
                        if(d[2]-1==idPlayer && p.getY()==d[0]){
                            listCoord.add(new int[]{(int) p.getX(), (int) p.getY()});
                        }
                    }else if(isRow(row)){
                        if(d[2]-1==idPlayer && p.getX()==d[1]){
                            listCoord.add(new int[]{(int) p.getX(), (int) p.getY()});
                        }
                    }else if(isDiagonal(row)){
                        if(d[2]-1==idPlayer && (p.getY()==d[0] || p.getX()==d[1])){
                            listCoord.add(new int[]{(int) p.getX(), (int) p.getY()});
                        }
                    }
                }
            }
        }

        if(listCoord.size()==0){
            int random = loto.nextInt(validCells.size());
            return new int[]{(int) validCells.get(random).getX(), (int) validCells.get(random).getY()};
        }else{
            int random = loto.nextInt(listCoord.size());
            return listCoord.get(random);
        }

    }

    public int[] findPushDice(List<List<int[]>> alignmentFound, List<int[]> validCells, int[] dicePut){
        List<int[]> listCoord = new ArrayList<>();
        int idPlayer = 1 - model.getIdPlayer();
        for (List<int[]> row : alignmentFound) {
            for(int[] d : row){
                if(d[2]-1 == idPlayer){
                    for(int[] coord : validCells){
                        int destX = coord[0];
                        int destY = coord[1];
                        int startX = dicePut[0];
                        int startY = dicePut[1];

                        if(isCol(row) && startY==d[0]){
                            if((startX<d[1] && destX>=d[1] && destX>startX) ||
                               (startX>d[1] && destX<=d[1] && destX<startX)){
                                listCoord.add(coord);
                            }
                        }else if(isRow(row) && startX==d[1]){
                            if((startY<d[0] && destY>=d[0] && destY>startY) ||
                               (startY>d[0] && destY<=d[0] && destY<startY)){
                                listCoord.add(coord);
                            }
                        }else if(isDiagonal(row)){
                            if((startY==d[0] && startX<d[1] && destX>=d[1] && destX>startX) ||
                               (startY==d[0] && startX>d[1] && destX<=d[1] && destX<startX) ||
                               (startX==d[1] && startY<d[0] && destY>=d[0] && destY>startY) ||
                               (startX==d[1] && startY>d[0] && destY<=d[0] && destY<startY)){
                                listCoord.add(coord);
                            }
                        }
                    }
                }
            }
        }

        if(listCoord.size()==0){
            int random = loto.nextInt(validCells.size());
            return validCells.get(random);
        }else{
            int random = loto.nextInt(listCoord.size());
            return listCoord.get(random);
        }
    }

    private boolean isRow(List<int[]> row) {
        return row.get(0)[0] == row.get(1)[0];
    }

    private boolean isCol(List<int[]> row) {
        return row.get(0)[1] == row.get(1)[1];
    }

    private boolean isDiagonal(List<int[]> row) {
        return row.get(2)[1] == row.get(2)[0];
    }

}