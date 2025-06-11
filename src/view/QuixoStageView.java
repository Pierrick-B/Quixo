package view;

import boardifier.control.Logger;
import boardifier.model.GameException;
import boardifier.model.GameStageModel;
import boardifier.view.ClassicBoardLook;
import boardifier.view.GameStageView;

import boardifier.view.TextLook;
import model.QuixoStageModel;

public class QuixoStageView extends GameStageView {

    public QuixoStageView(String name, GameStageModel gameStageModel) {
        super(name, gameStageModel);
    }

    @Override
    public void createLooks() throws GameException {
        QuixoStageModel model = (QuixoStageModel) gameStageModel;
<<<<<<< HEAD
=======

>>>>>>> 8c8ff32 (change all view, first version)
        addLook(new TextLook(24, "0x000000", model.getPlayerName()));
        addLook(new DiceGridLook(500, model.getGrid()));

        for(int i=0;i<25;i++) {
            addLook(new DiceLook(25, model.getDices()[i]));
        }
        Logger.debug("finished creating game stage looks", this);

    }
}
