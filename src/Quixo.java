import boardifier.control.Logger;
import boardifier.model.GameException;
import boardifier.view.View;
import boardifier.control.StageFactory;
import boardifier.model.Model;
import controller.QuixoController;
import util.ConsoleManager;

import java.io.IOException;

public class Quixo {

    public static void main(String[] args) {

        Logger.setLevel(Logger.LOGGER_TRACE);
        Logger.setVerbosity(Logger.VERBOSE_HIGH);

        int mode = -1;
         do {
             try {
                System.out.println("Welcome to Quixo ! \nPlease, choose the players : ");
                System.out.println("0 - Player Vs Player");
                System.out.println("1 - Player Vs Bot");
                System.out.println("2 - Bot Vs Bot\nYou can stop the game with the word exit. Enjoy the game ! \n");
                String prompt = ConsoleManager.consoleIn.readLine();
                try {
                    mode = Integer.parseInt(prompt);
                } catch (NumberFormatException e) {
                    mode = -1;
                }
             } catch (IOException e) {
                 System.out.println("An error occurred while reading input. Please try again.");
             }
        } while (mode==-1 || mode<0 || mode>2);

        int[] botMode=new int[mode];

        for (int i = 0; i < mode; i++) {
            botMode[i] = -1 ;
            do {
                try {
                    System.out.println("Please choose the bot "+ (i+1) +" : ");
                    System.out.println("0 - Bot 1");
                    System.out.println("1 - Bot 2");
                    String prompt = ConsoleManager.consoleIn.readLine();
                    try {
                        botMode[i] = Integer.parseInt(prompt);
                    } catch (NumberFormatException e) {
                        botMode[i] = -1;
                    }
                } catch (IOException e) {
                    System.out.println("An error occurred while reading input. Please try again.");
                }
            }while(botMode[i] > 1 || botMode[i] < 0);
        }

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