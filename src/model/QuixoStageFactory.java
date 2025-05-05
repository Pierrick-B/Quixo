package model;

import boardifier.model.ContainerElement;
import boardifier.model.GameStageModel;
import boardifier.model.StageElementsFactory;
import boardifier.model.TextElement;

public class QuixoStageFactory extends StageElementsFactory {
    private QuixoStageModel stageModel ;

    public QuixoStageFactory(GameStageModel model) {
        super(model);
        this.stageModel = (QuixoStageModel) model ;
    }

    @Override
    public void setup() {
        

    }
}