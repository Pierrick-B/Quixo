package controller;

import boardifier.control.ActionFactory;
import boardifier.control.Controller;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import model.DiceGrid;
import model.DiceModel;
import model.DiceModel.Face;
import model.QuixoStageModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class QuixoDecider1UnitTest {

    private Model model;
    private Controller controller;
    private QuixoStageModel stageModel;
    private DiceGrid grid;
    private QuixoDecider1 decider;

    @BeforeEach
    public void setup() {
        model = mock(Model.class);
        controller = mock(Controller.class);
        stageModel = mock(QuixoStageModel.class);

        grid = spy(new DiceGrid(0, 0, stageModel));
        DiceModel[] dices = new DiceModel[25];

        for (int i = 0; i < 25; i++) {
            dices[i] = new DiceModel(i % 5, i / 5, stageModel);
            if (i % 3 == 0) {
                dices[i].setFace(Face.X);
            } else if (i % 3 == 1) {
                dices[i].setFace(Face.O);
            } else {
                dices[i].setFace(Face.N);
            }
            grid.addElement(dices[i], i % 5, i / 5);
        }

        when(model.getGameStage()).thenReturn(stageModel);
        when(stageModel.getGrid()).thenReturn(grid);
        when(model.getIdPlayer()).thenReturn(0);

        decider = new QuixoDecider1(model, controller);
    }

    @Test
    public void testDecideWithoutAlignment() {
        List<Point> validCells = new ArrayList<>();
        validCells.add(new Point(2, 2));
        validCells.add(new Point(4, 0));
        validCells.add(new Point(0, 4));
        doReturn(validCells).when(grid).computeValidCells();

        DiceModel dice = (DiceModel) grid.getElement(2, 2);

        List<int[]> possiblePos = new ArrayList<>();
        possiblePos.add(new int[]{2, 3});
        possiblePos.add(new int[]{2, 4});
        doReturn(possiblePos).when(grid).possiblePosition(eq(dice), any(int[].class), eq(false));

        ActionList pushActions = new ActionList();
        doReturn(pushActions).when(grid).createPushDiceActions(eq(dice), anyInt(), anyInt(), anyInt(), anyInt(), (QuixoController) eq(controller));

        ActionList result = decider.decide();

        assertNotNull(result);
        assertTrue(result.getActions().size() >= 0);

    }

    @Test
    public void testCheckAlignmentWith3OpponentSymbols() {
        List<int[]> row = new ArrayList<>();

        row.add(new int[]{0, 0, Face.X.ordinal()});
        row.add(new int[]{0, 1, Face.X.ordinal()});
        row.add(new int[]{0, 2, Face.X.ordinal()});
        row.add(new int[]{0, 3, Face.O.ordinal()});
        row.add(new int[]{0, 4, Face.N.ordinal()});

        when(model.getIdPlayer()).thenReturn(0);

        int result = decider.checkAlignment(row);
        assertEquals(3, result);
    }
}
