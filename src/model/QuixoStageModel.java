package model;

import boardifier.model.GameStageModel;
import boardifier.model.Model;
import boardifier.model.StageElementsFactory;
import boardifier.model.TextElement;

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





}
