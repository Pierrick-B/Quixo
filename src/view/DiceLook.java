package view;

import boardifier.model.GameElement;
import boardifier.view.ConsoleColor;
import boardifier.view.ElementLook;
import model.DiceModel;

public class DiceLook extends ElementLook {
    private Rectangle square;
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

    }

    protected void render() {
        DiceModel dice = (DiceModel) element;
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
    
    }
}