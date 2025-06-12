package view;

import boardifier.model.GameElement;
import boardifier.view.ElementLook;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Bounds;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;
import model.DiceModel;

/**
 * Visual representation of a dice in the Quixo game
 * Handles the rendering and animation of dice elements
 */
public class DiceLook extends ElementLook {
    private Rectangle square;
    private int width;
    private int height;
    private Timeline colorTimeline;
    private double hue = 0;

    /**
     * Creates a new DiceLook for rendering a dice
     * 
     * @param length the size of the dice in pixels
     * @param element the game element to associate with this look
     */
    public DiceLook(int length, GameElement element) {
        super(element);
        this.width = length;
        this.height = length;
        render();
    }

    /**
     * Updates the display when the dice becomes playable
     */
    public void changePlayable() {
        DiceModel dice = (DiceModel) getElement();
        if (dice.isPlayable()) {
            updateDisplay();
        }
    }

    /**
     * Called when the dice is selected
     */
    public void onSelection() {    }    /**
     * Called when the face of the dice changes
     * Updates the display to show the new face
     */
    @Override
    public void onFaceChange() {
        updateDisplay();
    }

    /**
     * Updates the display of this element by clearing shapes and re-rendering
     */
    public void updateDisplay() {
        // Stop any existing animation before clearing shapes
        cleanup();
        clearShapes();
        render();
    }

    /**
     * Renders the visual representation of the dice
     */
    protected void render() {
        DiceModel dice = (DiceModel) element;
        square = new Rectangle(-width / 2, -height / 2, width, height);

        // By default, set the stroke to black and width to 1
        square.setStroke(Color.BLACK);
        square.setStrokeWidth(1);
        
        if (dice.isWin()){
            // For winning dice, set up and start the RGB animation
            setupAnimation();
            startAnimation();
        } else if (dice.isSelect()){
            square.setFill(Color.BLUE);
        } else if (dice.isDestSelect()){
            square.setFill(Color.LIGHTBLUE);
        } else if(dice.isPlayable()){
            square.setFill(Color.GREEN);
        } else if (dice.getFace() == DiceModel.Face.N) {
            square.setFill(Color.WHITE);
        } else {
            square.setFill(Color.BLACK);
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

    /**
     * Cleans up resources when this look is removed or updated
     * Stops any running animation and releases resources
     */
    public void cleanup() {
        stopAnimation();
        colorTimeline = null;
    }

    /**
     * Handles visibility changes and manages the animation state accordingly
     * Stops animations when dice becomes invisible and restarts them when visible
     */
    @Override
    public void onVisibilityChange() {
        super.onVisibilityChange();
        
        DiceModel dice = (DiceModel) getElement();
        if (!dice.isVisible()) {
            // If the dice becomes invisible, stop the animation
            stopAnimation();
        } else if (dice.isVisible() && dice.isWin() && colorTimeline != null) {
            // If the dice becomes visible and is in win state, ensure animation is running
            startAnimation();
        }
    }

    /**
     * Updates the display when a dice win state changes
     * Triggers the RGB animation for winning dice
     */
    public void onWinStateChange() {
        updateDisplay();
    }

    /**
     * Sets up the RGB color animation for winning dice
     */
    private void setupAnimation() {
        colorTimeline = new Timeline(
            new KeyFrame(Duration.millis(50), event -> {
                // Change the hue for rainbow effect
                hue = (hue + 5) % 360;
                
                // Add pulsating effect by varying brightness and saturation
                double position = colorTimeline.getCurrentTime().toMillis() / 2000.0;
                double brightness = 0.7 + 0.3 * Math.sin(position * 2 * Math.PI);
                double saturation = 0.8 + 0.2 * Math.cos(position * 2 * Math.PI);
                
                Color newColor = Color.hsb(hue, saturation, brightness);
                square.setFill(newColor);
                
                // Vary the stroke width for a pulsating border effect
                double strokeWidth = 1.5 + Math.sin(position * 2 * Math.PI) * 0.5;
                square.setStrokeWidth(strokeWidth);
                square.setStroke(Color.hsb((hue + 180) % 360, saturation, brightness)); // Complementary color for stroke
            })
        );
        colorTimeline.setCycleCount(Timeline.INDEFINITE);
    }


    /**
     * Starts the RGB animation for winning dice
     */
    private void startAnimation() {
        if (colorTimeline != null) {
            colorTimeline.play();
        }
    }
    
    /**
     * Stops the RGB animation for winning dice
     */
    private void stopAnimation() {
        if (colorTimeline != null) {
            colorTimeline.stop();
        }
    }
}