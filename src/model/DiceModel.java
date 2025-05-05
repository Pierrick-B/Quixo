package model;

import boardifier.model.ElementTypes;
import boardifier.model.GameElement;
import boardifier.model.GameStageModel;

public class DiceModel extends GameElement {
    private static enum faces {N, X, O} ;
    private faces face ;

    public DiceModel(GameStageModel gameStageModel) {
        super(gameStageModel);
        face = faces.N ;
    }

    public DiceModel(int x, int y, GameStageModel gameStageModel) {
        super(x, y, gameStageModel);
        face = faces.N ;
    }

    public static faces[] getAllFacesType() {
        return faces.values();
    }

    public faces getFace() {
        return face ;
    }

    public void setFace(faces face) {
        this.face = face ;
    }


}