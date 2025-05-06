package model;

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
        ArrayList<DiceModel> diagonal1= new ArrayList<>();
        ArrayList<DiceModel> diagonal2 = new ArrayList<>();

        DiceModel.Face faceWinner = DiceModel.Face.N;

        for (int i=0; i<5; i++){
            diagonal1.add((DiceModel) grid.getElement(i, i));
            diagonal2.add((DiceModel) grid.getElement(5-i, 5-i));
            ArrayList<DiceModel> listrow = new ArrayList<>();
            ArrayList<DiceModel> listcol = new ArrayList<>();
            //row
            for (int j = 0; j<5; j++){
                listrow.add((DiceModel) grid.getElement(i, j));
                if (checkFace(listrow)) {
                    faceWinner = diagonal1.get(i).getFace();
                    break;
                }
            }
            //column
            for (int j = 0; j<5; j++){
                listcol.add((DiceModel) grid.getElement(j, i));
                if (checkFace(listcol)) {
                    faceWinner = diagonal1.get(i).getFace();
                    break;
                }
            }
        }
        //diagonals
        if (checkFace(diagonal1))
            faceWinner = diagonal1.get(0).getFace();
        if (checkFace(diagonal2))
            faceWinner = diagonal2.get(0).getFace();

        if (faceWinner == DiceModel.Face.O)
            idWinner = 1;

        if (faceWinner == DiceModel.Face.X)
            idWinner = 0;

        System.out.println("The winner is player "+idWinner);
        model.setIdWinner(idWinner);
        model.stopStage();
    }


    public boolean pushDice(DiceModel dice, int x, int y) {
        int mode ;

        int videX = 0 ;
        int videY = 0 ;
        for (int i=0 ; i<this.getDices().length; i++) {
            if (this.getDices()[i] == null) {
                videX = i%5 ;
                videY = i/5 ;
                break;
            }
        }

        if (x == videX) {mode = 0 ;}
        else if (y == videY) {mode = 1 ;}
        else {return false ;}

        if (mode == 0) {
            for (int i = videY*5 + videX; i > 0 ; i -= 5) {
                
            }
        }

        return true ;
    }

}
