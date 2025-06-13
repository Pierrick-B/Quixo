package model;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.model.*;
import boardifier.model.action.ActionList;

import java.util.ArrayList;

public class QuixoStageModel  extends GameStageModel {
    //new variables static of the states of the game
    public final static int STATE_SELECTDICE = 1; 
    public final static int STATE_SELECTDEST = 2; 


    private int nbDice;
    private DiceModel[] dices;
    private DiceGrid grid;
    private TextElement playerName;

    public QuixoStageModel(String name, Model model) {
        super(name, model);
        this.nbDice = 25;
        state = STATE_SELECTDICE;

    }

    public DiceGrid  getGrid() {return this.grid;}

    public void setGrid(DiceGrid grid){
        this.grid = grid;
        addContainer(grid);
    }


    public DiceModel[] getDices() {return this.dices;}


    public void setDices(DiceModel[] dices) {
        this.dices = dices;
        for(int i=0;i<nbDice;i++) {
            addElement(dices[i]);
        }
    }

    public TextElement getPlayerName() {
        return playerName;
    }

    public void setPlayerName(TextElement playerName) {
        this.playerName = playerName;
        addElement(playerName);
    }

    @Override
    public StageElementsFactory getDefaultElementFactory() {
        return new QuixoStageFactory(this);
    }

    public boolean checkFace(ArrayList<DiceModel.Face> row){
        for (int i=1; i<row.size(); i++){
            if (row.get(i) == DiceModel.Face.N)
                return false;
            if (row.get(0)!=row.get(i))
                return false;
            }
        return true;
    }

    public ArrayList<ArrayList<DiceModel>> computePartyResult(){
        int idWinner = -1;
        ArrayList<DiceModel.Face> diagonal1= new ArrayList<>();
        ArrayList<DiceModel.Face> diagonal2 = new ArrayList<>();
        ArrayList<DiceModel> diagonal1Dice= new ArrayList<>();
        ArrayList<DiceModel> diagonal2Dice = new ArrayList<>();
        ArrayList<DiceModel.Face> faceWinner = new ArrayList<>();
        ArrayList<ArrayList<DiceModel>> listWin = new ArrayList<>();
        ArrayList<ArrayList<DiceModel>> listWinFoud = new ArrayList<>();

        for (int i=0; i<5; i++){
            DiceModel diceD = (DiceModel) grid.getElement(i, i);
            diagonal1.add(diceD.getFace());
            diagonal1Dice.add(diceD);
            DiceModel diceD2 = (DiceModel) grid.getElement(i, 4-i);
            diagonal2.add(diceD2.getFace());
            diagonal2Dice.add(diceD2);

            ArrayList<DiceModel.Face> listrow = new ArrayList<>();
            ArrayList<DiceModel.Face>listcol = new ArrayList<>();
            ArrayList<DiceModel> listrowDice = new ArrayList<>();
            ArrayList<DiceModel>listcolDice = new ArrayList<>();
            //row
            for (int j = 0; j<5; j++){
                DiceModel diceRow = (DiceModel) grid.getElement(i, j);
                listrow.add(diceRow.getFace());
                listrowDice.add(diceRow);
                DiceModel diceCol = (DiceModel) grid.getElement(j, i);
                listcol.add(diceCol.getFace());
                listcolDice.add(diceCol);
            }
            if (checkFace(listrow)) {
                faceWinner.add(listrow.get(0));
                listWin.add(listrowDice);
            }
            if (checkFace(listcol)) {
                faceWinner.add(listcol.get(0));
                listWin.add(listcolDice);
            }
        }

        //diagonals
        if (checkFace(diagonal1)) {
            faceWinner.add(diagonal1.get(0));
            listWin.add(diagonal1Dice);
        }
        if (checkFace(diagonal2)) {
            faceWinner.add(diagonal2.get(1));
            listWin.add(diagonal2Dice);
        }
        System.out.println(faceWinner);
        System.out.println(model.getIdPlayer());

        if(faceWinner.size()==1) {
            if (faceWinner.contains(DiceModel.Face.O))
                idWinner = 1;
            if (faceWinner.contains(DiceModel.Face.X))
                idWinner = 0;
            listWinFoud.add(listWin.get(0));
        }

        if ((faceWinner.contains(DiceModel.Face.O)) && (faceWinner.contains(DiceModel.Face.X)))
            if(model.getIdPlayer() == 0) {
                idWinner = 1;
                for(ArrayList<DiceModel> row : listWin) {
                    if(row.get(0).getFace().ordinal()==2){
                        listWinFoud.add(row);
                    }
                }
            } else {
                idWinner = 0;
                for(ArrayList<DiceModel> row : listWin) {
                    if(row.get(0).getFace().ordinal()==1){
                        listWinFoud.add(row);
                    }
                }
            }

        if(idWinner != -1){
            System.out.println("The winner is player "+(idWinner+1));
            model.setIdWinner(idWinner);
            model.stopStage();
            return listWinFoud;
        }
        return null;
    }


}
