package model;

import boardifier.model.GameStageModel;
import boardifier.model.Model;
import boardifier.model.StageElementsFactory;

public class QuixoStageModel  extends GameStageModel {

    public QuixoStageModel(String name, Model model) {
        super(name, model);
    }

    @Override
    public StageElementsFactory getDefaultElementFactory() {
        return null;
    }
}
