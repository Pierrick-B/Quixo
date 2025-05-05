package model;

import boardifier.model.GameStageModel;
import boardifier.model.Model;
import boardifier.model.StageElementsFactory;
import boardifier.model.TextElement;

import java.util.ArrayList;

public class QuixoStageModel  extends GameStageModel {

    private int nbDice;
    private DiceModel[] dice;
    private DiceGrid grid;
    private TextElement playerName;

    public QuixoStageModel(String name, Model model) {
        super(name, model);
        this.nbDice = 25;
    }

    public DiceGrid  getGrid() {return this.grid;}
    public void setgrid(DiceGrid grid){
        this.grid = grid;
        addContainer(grid);
    }

    public DiceModel[] getDice() {return dice;}
    public void setDice(DiceModel[] dice ) {
        this.dice = dice;
        for(int i=0;i<nbDice;i++) {
            addElement(dice[i]);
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
        return null;
    }

    public boolean checkFace(ArrayList<DiceModel> row){
        for (int i=1; i< row.size()-1; i++){
            if (row.get(0).getFace()!= row.get(i).getFace()){
                return false;
            }
        }
        return true;
    }

    private void computePartyResult(){
        int idWinner = -1;
        DiceModel[] diagonal= new DiceModel[5];
        int row =5;
        int col=5;
        DiceModel.faces faceWinner = DiceModel.faces.N;

        for (int i=0; i<5; i++){
            diagonal[i] = (DiceModel) grid.getElement(i, i);
            //row
            for (int j = 0; j<5; j++){
                ArrayList<DiceModel> list = new ArrayList<>();
                list.add((DiceModel) grid.getElement(i, j));
                if (checkFace(list)== true)
                    faceWinner = diagonal[i].getFace();
                    break;
            }
            //column
            for (int j = 0; j<5; j++){
                ArrayList<DiceModel> list = new ArrayList<>();
                list.add((DiceModel) grid.getElement(j, i));
                if (checkFace(list)== true)
                    break;
            }
        }

        if (faceWinner == DiceModel.faces.O)
            idWinner = 1;

        if (faceWinner == DiceModel.faces.X)
            idWinner = 0;

        System.out.println("The winner is player "+idWinner);
        model.setIdWinner(idWinner);
        model.stopStage();
    }

    }
}
