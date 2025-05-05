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
        this.stageModel.setGrid(new DiceGrid(0, 0, stageModel)) ;
        DiceModel[] dices = new DiceModel[25] ;
        int y = -1 ;
        for (int i = 0; i < 25; i++) {
            if (i % 5 == 0) {
                y++ ;
            }
            dices[i] = new DiceModel(i%5, y, stageModel) ;
        }
        this.stageModel.setDice(dices) ;
    }
}