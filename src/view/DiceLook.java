package view;

import boardifier.model.GameElement;
import boardifier.view.ConsoleColor;
import boardifier.view.ElementLook;
import model.DiceModel;

public class DiceLook extends ElementLook {

    public DiceLook(GameElement element) {
        super(element, 1, 1);
    }

    protected void render() {
        DiceModel dice = (DiceModel) element;

        if (dice.isJouable()) {
            if (dice.getFace() == DiceModel.Face.N) {
                shape[0][0] = ConsoleColor.WHITE + ConsoleColor.GREEN_BACKGROUND + " " + ConsoleColor.RESET;
            }else if (dice.getFace() == DiceModel.Face.O) {
                shape[0][0] = ConsoleColor.WHITE + ConsoleColor.GREEN_BACKGROUND + "O" + ConsoleColor.RESET;
            }else if (dice.getFace() == DiceModel.Face.X) {
                shape[0][0] = ConsoleColor.WHITE + ConsoleColor.GREEN_BACKGROUND + "X" + ConsoleColor.RESET;
            }
        }else{
            if (dice.getFace() == DiceModel.Face.N) {
                shape[0][0] = ConsoleColor.WHITE + ConsoleColor.WHITE_BACKGROUND + " " + ConsoleColor.RESET;
            }else if (dice.getFace() == DiceModel.Face.O) {
                shape[0][0] = ConsoleColor.WHITE + ConsoleColor.BLACK_BACKGROUND + "O" + ConsoleColor.RESET;
            }else if (dice.getFace() == DiceModel.Face.X) {
                shape[0][0] = ConsoleColor.WHITE + ConsoleColor.BLACK_BACKGROUND + "X" + ConsoleColor.RESET;
            }
        }


    }
}