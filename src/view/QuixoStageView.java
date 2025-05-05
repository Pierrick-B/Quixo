package view;

import boardifier.control.Logger;
import boardifier.model.GameException;
import boardifier.model.GameStageModel;
import boardifier.view.ClassicBoardLook;
import boardifier.view.ContainerLook;
import boardifier.view.GameStageView;

import boardifier.view.TextLook;
import model.HoleStageModel;
import model.QuixoStageModel;

public class QuixoStageView extends GameStageView {

    public QuixoStageView(String name, GameStageModel gameStageModel) {
        super(name, gameStageModel);
    }

    @Override
    public void createLooks() throws GameException {
        QuixoStageModel model = (QuixoStageModel) gameStageModel;


    }
}