package controller;

import boardifier.control.ActionFactory;
import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.model.GameElement;
import boardifier.model.GameStageModel;
import boardifier.model.Model;
import boardifier.model.Player;
import boardifier.model.action.ActionList;
import boardifier.view.View;
import model.DiceModel;
import model.QuixoStageModel;

import java.io.IOException;
import java.sql.SQLOutput;
import java.util.Scanner;

public class QuixoController extends Controller {

    public QuixoController(Model model, View view) {
        super(model, view);
    }

    @Override
    public void stageLoop() {
        update();
        while (!model.isEndStage()) {
            playTurn();
            endOfTurn();
            update();
        }
        endGame();
    }

    public boolean isPlayable(int[] coordinates) {
        return ((coordinates[0] == 0 || coordinates[0] == 4) && (coordinates[1] == 0 || coordinates[1] == 4));
    }

    private void playTurn() {
        Player currentPlayer = model.getCurrentPlayer();
        if (currentPlayer.getType() == Player.HUMAN) {
            analyseAndPlay(currentPlayer);
        } else {
            QuixoDecider decider = new QuixoDecider(model, this);
            ActionPlayer play = new ActionPlayer(model, this, decider, null);
            play.start();
        }
    }
}