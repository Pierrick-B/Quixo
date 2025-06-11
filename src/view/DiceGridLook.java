package view;

import boardifier.model.ContainerElement;
import boardifier.view.ClassicBoardLook;
import javafx.scene.paint.Color;

public class DiceGridLook extends ClassicBoardLook {

    public DiceGridLook(int size, ContainerElement element) {
        super(size/5, element, -1,Color.BEIGE, Color.DARKGRAY,0, Color.BLACK, 5, Color.BLACK, true);
        setHorizontalAlignment(ALIGN_CENTER);
        setVerticalAlignment(ALIGN_MIDDLE);
    }
}