package view;

import boardifier.model.GameElement;
import boardifier.view.ElementLook;
import javafx.geometry.Bounds;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import model.DiceModel;

public class DiceLook extends ElementLook {
    private Rectangle square;
    private int width;
    private int height;

    public DiceLook(int length, GameElement element) {
        super(element);
        this.width = length;
        this.height = length;
        render();
    }

    public void changePlayable() {
        DiceModel dice = (DiceModel) getElement();
        if (dice.isPlayable()) {
            updateDisplay();
        }
    }

    public void onSelection() {
    }


    @Override
    public void onFaceChange() {
        updateDisplay();
    }

    public void updateDisplay() {
        clearShapes();
        render();
    }

    protected void render() {
        DiceModel dice = (DiceModel) element;
        square = new Rectangle();
        square.setWidth(width);
        square.setHeight(height);

        if (dice.getFace() == DiceModel.Face.N) {
            square.setFill(Color.WHITE);
            square.setStroke(Color.BLACK);
            square.setStrokeWidth(1);
        } else {
            square.setFill(Color.BLACK);
            square.setStroke(Color.BLACK);
            square.setStrokeWidth(1);
        }
        addShape(square);

        if (dice.getFace() != DiceModel.Face.N) {
            Text text = new Text(String.valueOf(dice.getFace()));
            text.setFont(new Font(width * 0.6));
            text.setFill(Color.WHITE);
            Bounds bt = text.getBoundsInLocal();
            text.setX(-bt.getWidth() / 2);
            text.setY(bt.getHeight() / 4);
            addShape(text);
        }
    }
}