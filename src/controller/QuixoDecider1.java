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
        List<List<int[]>> alignementFound = searchAlignementAdverse();

        if(alignementFound.size() > 0) {
            int[] coordPutDice = findPutDice(alignementFound, validCells);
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
        ActionList actions = ActionFactory.generatePutInContainer(model, dice, "Quixo", coorDice[1], coorDice[0]);

        // phase 2
        List<int[]> allValidPositions = grid.possiblePosition(dice, coorDice, false);

        if(stratOn) {
            int[] coordPushDice = findPushDice(alignementFound, allValidPositions, coorDice);
            p2X = coordPushDice[0];
            p2Y = coordPushDice[1];
        }else{
            int random2 = loto.nextInt(allValidPositions.size());
            p2X = allValidPositions.get(random2)[0];
            p2Y = allValidPositions.get(random2)[1];
        }

        int[] coordDest = {p2X, p2Y};
        ActionList pushActions = grid.createPushDiceActions(dice, coorDice[0], coorDice[1], coordDest[0], coordDest[1], (QuixoController) control);
        actions.addAll(pushActions);

        return actions;
    }

    private List<List<int[]>> searchAlignementAdverse(){
        List<List<int[]>> alignementFound = new ArrayList<>();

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
            if (checkAlignement(listrow)==4) {
                alignementFound.add(listrow);
            }
            if (checkAlignement(listcol)==4) {
                alignementFound.add(listcol);
            }
        }

        //diagonals
        if (checkAlignement(diagonal1)==4)
            alignementFound.add(diagonal1);
        if (checkAlignement(diagonal2)==4)
            alignementFound.add(diagonal2);
        return alignementFound;
    }

    public int checkAlignement(List<int[]> row){
        int counter = 0;
        int idPlayer = 0;
        if(model.getIdPlayer()==0){
            idPlayer = 1;
        }
        for(int[] d : row){
            if(d[2]-1 == idPlayer){
                counter++;
            }
        }
        return counter;
    }

    public int[] findPutDice(List<List<int[]>> alignementFound, List<Point> validCells){
        int idPlayer = 0;
        if(model.getIdPlayer()==0){
            idPlayer = 1;
        }
        List<int[]> listCoord = new ArrayList<>();
        for (List<int[]> row : alignementFound) {

            if(row.get(0)[1]==row.get(1)[1]){

                for(int[] d : row){
                    for(Point p : validCells){
                        if(d[2]-1==idPlayer && p.getY()==d[0]){
                            listCoord.add(new int[]{(int) p.getX(), (int) p.getY()});
                        }
                    }
                }

            }else if(row.get(0)[0]==row.get(1)[0]){

                for(int[] d : row){
                    for(Point p : validCells){
                        if(d[2]-1==idPlayer && p.getX()==d[1]){
                            listCoord.add(new int[]{(int) p.getX(), (int) p.getY()});
                        }
                    }
                }

            }else if(row.get(2)[1]==row.get(2)[0]){

                for(int[] d : row){
                    for(Point p : validCells){
                        if(d[2]-1==idPlayer && (p.getY()==d[0] || p.getX()==d[1])){
                            listCoord.add(new int[]{(int) p.getX(), (int) p.getY()});
                        }
                    }
                }

            }
        }

        if(listCoord.size()==0){
            int random1 = loto.nextInt(validCells.size());
            return listCoord.get(random1);
        }else{
            int random = loto.nextInt(listCoord.size());
            return listCoord.get(random);
        }

    }

    public int[] findPushDice(List<List<int[]>> alignementFound, List<int[]> validCells, int[] dicePut){
        List<int[]> listCoord = new ArrayList<>();
        int idPlayer = 0;
        if(model.getIdPlayer()==0){
            idPlayer = 1;
        }
        for (List<int[]> row : alignementFound) {
            for(int[] d : row){
                if(d[2]-1 == idPlayer){
                    for(int[] coord : validCells){

                        if(row.get(0)[1]==row.get(1)[1] && dicePut[1]==d[0]){
                            if(dicePut[0]<d[1] && coord[0]>=d[1] && coord[0]>dicePut[0]){
                                listCoord.add(new int[]{coord[0], coord[1]});
                            }else if(dicePut[0]>d[1] && coord[0]<=d[1] && coord[0]<dicePut[0]){
                                listCoord.add(new int[]{coord[0], coord[1]});
                            }
                        }else if(row.get(0)[0]==row.get(1)[0] && dicePut[0]==d[1]){
                            if(dicePut[1]<d[0] && coord[1]>=d[0] && coord[1]>dicePut[1]){
                                listCoord.add(new int[]{coord[0], coord[1]});
                            }else if(dicePut[1]>d[0] && coord[1]<=d[0] && coord[1]<dicePut[1]){
                                listCoord.add(new int[]{coord[0], coord[1]});
                            }
                        }else if(row.get(2)[1]==row.get(2)[0] && (dicePut[1]==d[0] || dicePut[0]==d[1])){
                            if(dicePut[1]==d[0] && dicePut[0]<d[1] && coord[0]>=d[1] && coord[0]>dicePut[0]){
                                listCoord.add(new int[]{coord[0], coord[1]});
                            }else if(dicePut[1]==d[0] && dicePut[0]>d[1] && coord[0]<=d[1] && coord[0]<dicePut[0]){
                                listCoord.add(new int[]{coord[0], coord[1]});
                            }
                            if(dicePut[0]==d[1] && dicePut[1]<d[0] && coord[1]>=d[0] && coord[1]>dicePut[1]){
                                listCoord.add(new int[]{coord[0], coord[1]});
                            }else if(dicePut[0]==d[1] && dicePut[1]>d[0] && coord[1]<=d[0] && coord[1]<dicePut[1]){
                                listCoord.add(new int[]{coord[0], coord[1]});
                            }
                        }
                    }
                }
            }
        }

        if(listCoord.size()==0){
            int random1 = loto.nextInt(validCells.size());
            return validCells.get(random1);
        }else{
            int random = loto.nextInt(listCoord.size());
            return listCoord.get(random);
        }
    }

}