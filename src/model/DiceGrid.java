package model;

import boardifier.control.Logger;
import boardifier.model.GameStageModel;
import boardifier.model.ContainerElement;

import java.util.ArrayList;
import java.util.List;
import java.awt.*;

public class DiceGrid extends ContainerElement{

    public DiceGrid(String name, int x, int y, int nbRows, int nbCols, GameStageModel gameStageModel) {
        super(name, x, y, nbRows, nbCols, gameStageModel);
    }
}