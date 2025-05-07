package model;

import boardifier.model.GameElement;
import boardifier.model.GameStageModel;

public class DiceModel extends GameElement {
    public static final int X_DICE = 0 ;
    public static final int O_DICE = 1 ;

    public static enum Face {N, X, O} ;
    private Face face ;

    public DiceModel(GameStageModel gameStageModel) {
        super(gameStageModel);
        face = Face.N ;
    }

    public DiceModel(int x, int y, GameStageModel gameStageModel) {
        super(x, y, gameStageModel);
        face = Face.N ;
    }

    public Face getFace() {
        return face ;
    }

    public void setFace(Face face) {
        this.face = face ;
    }



}