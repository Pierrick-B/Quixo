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
        if (dice.getFace() == DiceModel.faces.N) {
            shape[0][0] = ConsoleColor.WHITE + ConsoleColor.WHITE_BACKGROUND + " " + ConsoleColor.RESET;
        }else if (dice.getFace() == DiceModel.faces.O) {
            shape[0][0] = ConsoleColor.WHITE + ConsoleColor.BLACK_BACKGROUND + "O" + ConsoleColor.RESET;
        }else if (dice.getFace() == DiceModel.faces.X) {
            shape[0][0] = ConsoleColor.WHITE + ConsoleColor.BLACK_BACKGROUND + "X" + ConsoleColor.RESET;
        }
    }
}