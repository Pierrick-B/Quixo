package controller;

import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.control.Decider;
import boardifier.control.Logger;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import boardifier.model.action.GameAction;
import boardifier.model.animation.Animation;
import javafx.application.Platform;
import java.util.List;

/**
 * Extension of ActionPlayer that adds a delay between bot actions
 * This class is used for Bot vs Bot mode to add a delay between each bot's move
 */
public class QuixoActionPlayer extends ActionPlayer {
    
    private static final long BOT_MOVE_DELAY_MS = 1000; // 1 second delay between bot moves
    
    public QuixoActionPlayer(Model model, Controller control, Decider decider, ActionList preActions) {
        super(model, control, decider, preActions);
    }
    
    public QuixoActionPlayer(Model model, Controller control, ActionList actions) {
        super(model, control, actions);
    }
    
    @Override
    public void run() {
        // First add a delay before the bot makes its move
        try {
            // Wait for 1 second to make the bot move visible to the player
            Thread.sleep(BOT_MOVE_DELAY_MS);
        } 
        catch (InterruptedException e) {
            Logger.info("Bot move delay was interrupted: " + e.getMessage());
        }
        
        // Then proceed with the normal action playing logic
        super.run();
    }
}
