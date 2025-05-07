package model;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.model.action.ActionList;
import boardifier.model.GameStageModel;
import boardifier.model.Model;
import boardifier.model.StageElementsFactory;
import boardifier.model.TextElement;

import java.util.ArrayList;

public class QuixoStageModel  extends GameStageModel {

    private int nbDice;
    private DiceModel[] dices;
    private DiceGrid grid;
    private TextElement playerName;

    public QuixoStageModel(String name, Model model) {
        super(name, model);
        this.nbDice = 25;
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
        for (int i=1; i< row.size(); i++){
            if (row.get(0)!= row.get(i)){
                return false;
            }
        }
        return true;
    }

    public void computePartyResult(){
        int idWinner = -1;
        ArrayList<DiceModel.Face> diagonal1= new ArrayList<>();
        ArrayList<DiceModel.Face> diagonal2 = new ArrayList<>();


        DiceModel.Face faceWinner = DiceModel.Face.N;

        for (int i=0; i<5; i++){
            DiceModel diceD = (DiceModel) grid.getElement(i, i);
            diagonal1.add(diceD.getFace());
            DiceModel diceD2 = (DiceModel) grid.getElement(4-i, 4-i);
            diagonal1.add(diceD2.getFace());

            ArrayList<DiceModel.Face> listrow = new ArrayList<>();
            ArrayList<DiceModel.Face>listcol = new ArrayList<>();
            //row
            for (int j = 0; j<5; j++){
                DiceModel dice = (DiceModel) grid.getElement(j, i);
                listrow.add(dice.getFace());
                if (checkFace(listrow)) {
                    faceWinner = diagonal1.get(i);
                    break;
                }
            }

            //column
            for (int j = 0; j<5; j++){
                DiceModel dice = (DiceModel) grid.getElement(j, i);
                listcol.add(dice.getFace());
                if (checkFace(listcol)) {
                    faceWinner = diagonal1.get(i);
                    break;
                }

            }
            for(int l =0; l< listcol.size(); l++ )
                System.out.println("col "+ listcol.get(l));

        }

        //diagonals
        if (checkFace(diagonal1))
            faceWinner = diagonal1.get(1);
        if (checkFace(diagonal2))
            faceWinner = diagonal2.get(1);

        if (faceWinner == DiceModel.Face.O)
            idWinner = 1;

        if (faceWinner == DiceModel.Face.X)
            idWinner = 0;

        if(idWinner != -1){
            System.out.println("The winner is player "+idWinner);
            model.setIdWinner(idWinner);
            model.stopStage();
        }


    }


}
