package model;

import boardifier.control.Logger;
import boardifier.model.GameElement;
import boardifier.model.GameStageModel;
import boardifier.model.animation.Animation;
import boardifier.model.animation.AnimationStep;

public class DiceModel extends GameElement {
    public static final int X_DICE = 0 ;
    public static final int O_DICE = 1 ;

    public static enum Face {N, X, O} ;
    private Face face ;
    private boolean jouable;
    private boolean win;
    private boolean select;
    private boolean destSelect;

    public DiceModel(GameStageModel gameStageModel) {
        super(gameStageModel);
        face = Face.N ;
        jouable = false;
        win = false;
    }

    public DiceModel(int x, int y, GameStageModel gameStageModel) {
        super(x, y, gameStageModel);
        face = Face.N ;
        jouable = false;
    }

    public Face getFace() {
        return face ;
    }

    public boolean isPlayable() {
        return jouable;
    }

    public void setJouable(boolean jouable) {
        this.jouable = jouable;
    }

    public void setFace(Face face) {
        this.face = face ;
        addChangeFaceEvent();
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public void setSelect(boolean select) {
        this.select = select;
    }

    public void setDestSelect(boolean destSelect) {
        this.destSelect = destSelect;
    }

    public boolean isWin() {
        return win;
    }

    public boolean isSelect() {
        return select;
    }

    public boolean isDestSelect() {
        return destSelect;
    }

    public void update() {
        
        if (animation != null) {
            AnimationStep step = animation.next();
            if (step == null) {
                animation = null;
            }
            else if (step == Animation.NOPStep) {
                Logger.debug("nothing to do", this);
            }
            else {
                Logger.debug("move animation", this);
                setLocation(step.getInt(0), step.getInt(1));
            }
        }
    }


}