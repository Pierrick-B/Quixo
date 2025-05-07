import boardifier.control.Logger;
import boardifier.model.GameException;
import boardifier.view.View;
import boardifier.control.StageFactory;
import boardifier.model.Model;
import controller.QuixoController;

import java.util.Scanner;

public class Quixo {

    public static void main(String[] args) {

        Logger.setLevel(Logger.LOGGER_TRACE);
        Logger.setVerbosity(Logger.VERBOSE_HIGH);

        int mode = -1;
        Scanner scanner = new Scanner(System.in);
        do {
            System.out.println("Welcome to Quixo ! \nPlease, choose the players : ");
            System.out.println("0 - Player Vs Player");
            System.out.println("1 - Player Vs Bot");
            System.out.println("2 - Bot Vs Bot\nYou can stop the game with the word exit. Enjoy the game ! \n");
            String prompt = scanner.nextLine();
            try {
                mode = Integer.parseInt(prompt);
            } catch (NumberFormatException e) {
                mode = -1;
            }
        }while (mode==-1 || mode<0 || mode>2);
        
        Model model = new Model();
        if (mode == 0) {
            model.addHumanPlayer("player1");
            model.addHumanPlayer("player2");
        }
        else if (mode == 1) {
            model.addHumanPlayer("player");
            model.addComputerPlayer("computer");
        }
        else if (mode == 2) {
            model.addComputerPlayer("computer1");
            model.addComputerPlayer("computer2");
        }
        StageFactory.registerModelAndView("Quixo", "model.QuixoStageModel", "view.QuixoStageView");
        View quixoView = new View(model);
        QuixoController control = new QuixoController(model,quixoView);
        control.setFirstStageName("Quixo");
        try {
            control.startGame();
            control.stageLoop();
        }
        catch(GameException e) {
            System.out.println("Cannot start the game. Abort");
        }
    }
}