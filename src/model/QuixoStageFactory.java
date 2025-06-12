package model;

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

        // create the text that displays the player name and put it in 0,0 in the virtual space
        TextElement text = new TextElement(stageModel.getCurrentPlayerName(), stageModel);
        text.setLocation(25,25);
        stageModel.setPlayerName(text);

        // create the board, in 0,1 in the virtual space
        DiceGrid board = new DiceGrid(0, 40, stageModel);
        // assign the board to the game stage model
        stageModel.setGrid(board);

        DiceModel[] dices = new DiceModel[25] ;
        for (int i = 0; i < 25; i++) {
            dices[i] = new DiceModel(i%5, i/5, stageModel) ;
            board.addElement(dices[i], i%5, i/5);
        }
        this.stageModel.setDices(dices) ;
    }
}