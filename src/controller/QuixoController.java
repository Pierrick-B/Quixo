package controller;

import boardifier.control.Controller;
import boardifier.model.Model;
import boardifier.view.View;

public class QuixoController extends Controller {

    public QuixoController(Model model, View view) {
        super(model, view);
    }

    @Override
    public void stageLoop() {

    }

    public boolean isPlayable(){
        return true;
    }

    public void playTurn() {
        //différencier humain de l'ordi
    }

    public void endOfTurn() {

    }

    public void update() {

    }

    public void endGame() {

    }

    public void analyseAndPlay() {
        //tour pour le joueur humain
    }
}
