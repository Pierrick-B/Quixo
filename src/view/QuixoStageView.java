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

        addLook(new TextLook(model.getPlayerName()));
        addLook(new ClassicBoardLook(2, 4, model.getGrid(), 1, 1, true));

        for(int i=0;i<25;i++) {
            addLook(new DiceLook(model.getDices()[i]));
        }
        Logger.debug("finished creating game stage looks", this);

    }
}
