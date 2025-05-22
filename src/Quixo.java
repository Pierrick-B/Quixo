import boardifier.control.Logger;
import boardifier.model.GameException;
import boardifier.view.View;
import boardifier.control.StageFactory;
import boardifier.model.Model;
import controller.QuixoController;
import util.ConsoleManager;

import util.Profiler;

import java.io.IOException;

public class Quixo {

    public static void main(String[] args) {
        // Logger.setLevel(Logger.LOGGER_TRACE);
        // Logger.setVerbosity(Logger.VERBOSE_HIGH);

        boolean playAgain = true;

        do {
            playGame();
            playAgain = askToPlayAgain();
        } while (playAgain);

        System.out.println("Thanks for playing Quixo!");
    }

    private static boolean askToPlayAgain() {
        System.out.println("\nWould you like to play another game? (y/n)");
        try {
            String answer = ConsoleManager.consoleIn.readLine().toLowerCase();
            return answer.equals("o") || answer.equals("oui") || answer.equals("y") || answer.equals("yes");
        } catch (IOException e) {
            System.out.println("An error occurred while reading your answer. Back to main menu.");
            return true;
        }
    }

    private static void playGame() {
        int mode = -1;
        do {
            try {
                System.out.println("\n======================================");
                System.out.println("Welcome to Quixo! \nPlease choose your game mode : ");
                System.out.println("0 - Player vs Player");
                System.out.println("1 - Player vs Bot");
                System.out.println("2 - Bot vs Bot\nYou can stop the game with the word ‘exit’. Enjoy the game!\n");
                String prompt = ConsoleManager.consoleIn.readLine();
                try {
                    mode = Integer.parseInt(prompt);
                } catch (NumberFormatException e) {
                    mode = -1;
                }
            } catch (IOException e) {
                System.out.println("An error occurred during playback. Please try again.");
            }
        } while (mode == -1 || mode < 0 || mode > 2);

        String[] playerName = new String[2 - mode];
        int[] botMode = new int[mode];

        for (int i = 0; i < playerName.length; i++) {
            playerName[i] = "";
            boolean sameName;
            do {
                sameName = false;
                try {
                    System.out.println("Please select player name" + (i + 1) + " : ");
                    playerName[i] = ConsoleManager.consoleIn.readLine();
                    if (i == 1 && playerName[1].equals(playerName[0])) {
                        System.out.println("Please choose a different name");
                        sameName = true;
                    }
                } catch (IOException e) {
                    System.out.println("An error has occurred during playback. Please try again.");
                }
            } while (playerName[i].equals("") || sameName);
        }

        for (int i = 0; i < botMode.length; i++) {
            botMode[i] = -1;
            do {
                try {
                    System.out.println("Please select bot level " + (i + 1) + " : ");
                    System.out.println("0 - Easy bot");
                    System.out.println("1 - Hard bot");
                    String prompt = ConsoleManager.consoleIn.readLine();
                    try {
                        botMode[i] = Integer.parseInt(prompt);
                    } catch (NumberFormatException e) {
                        botMode[i] = -1;
                    }
                } catch (IOException e) {
                    System.out.println("An error has occurred during playback. Please try again.");
                }
            } while (botMode[i] > 1 || botMode[i] < 0);
        }

        Model model = new Model();
        if (mode == 0) {
            model.addHumanPlayer(playerName[0]);
            model.addHumanPlayer(playerName[1]);
        } else if (mode == 1) {
            model.addHumanPlayer(playerName[0]);
            model.addComputerPlayer("computer");
        } else if (mode == 2) {
            model.addComputerPlayer("computer1");
            model.addComputerPlayer("computer2");
        }

        StageFactory.registerModelAndView("Quixo", "model.QuixoStageModel", "view.QuixoStageView");
        View quixoView = new View(model);
        QuixoController control = new QuixoController(model, quixoView);
        control.addBotMode(botMode);
        control.setFirstStageName("Quixo");

        try {
            control.startGame();
            control.stageLoop();
        } catch (GameException e) {
            System.out.println("Unable to start the game. Abort.");
        }
    }
}

