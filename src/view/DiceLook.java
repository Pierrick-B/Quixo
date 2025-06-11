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
<<<<<<< HEAD

    public DiceLook(GameElement element) {
        super(element);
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
=======
    private int width;
    private int height; 

    public DiceLook(int lenght, GameElement element) {
        super(element);
        this.width = lenght;
        this.height = lenght;
        render()
    }

    public void changePlayable(){
        DiceModel dice = (DiceModel) getElement();
        StackPane root = new StackPane();
        if (dice.isPlayable()) {
            square.setFill(Color.BLACK);
            root.setStyle("-fx-background-color: green;");

            if (dice.getFace() == DiceModel.Face.N) {
                root.getChildren().add(square);
            } else {
                Text text = new Text(String.valueOf(dice.getFace()));
                text.setFont(new Font(24));
                text.setFill(Color.WHITE);
                root.getChildren().addAll(square, text);
            }
            
        addShape(root);
    }

    public void onSelection(){

>>>>>>> 8c8ff32 (change all view, first version)
    }

    protected void render() {
        DiceModel dice = (DiceModel) element;
<<<<<<< HEAD
        square = new Rectangle(-40, -40, 80, 80);

        if (dice.getFace() == DiceModel.Face.N) {
            square.setFill(Color.WHITE);
        } else {
            square.setFill(Color.BLACK);
        }
        square.setStroke(Color.BLACK);
        square.setStrokeWidth(1);
        addShape(square);

        if (dice.getFace() != DiceModel.Face.N) {
            Text text = new Text(String.valueOf(dice.getFace()));
            text.setFont(new Font(80 * 0.6));
            text.setFill(Color.WHITE);
            Bounds bt = text.getBoundsInLocal();
            text.setX(-bt.getWidth() / 2);
            text.setY(bt.getHeight() / 4);
            addShape(text);
        }
=======
        square = new Rectangle();
        square.setWidth(width);
        square.setHeight(height);

        if (dice.getFace() == DiceModel.Face.N) {
            square.setFill(Color.WHITE_BACKGROUND);
            
        }else{
            square.setFill(Color.BLACK);
            Text text = new Text(String.valueOf(dice.getFace()));
            text.setFont(new Font(24));
            text.setFill(Color.WHITE);
            Bounds bt = text.getBoundsInLocal();
            text.setX(-bt.getWidth()/2);
            text.setY(text.getBaselineOffset()/2-4);
            addShape(text);
        }
        
        addShape(square);
    
>>>>>>> 8c8ff32 (change all view, first version)
    }
}