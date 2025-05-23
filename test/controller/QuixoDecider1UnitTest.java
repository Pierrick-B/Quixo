package controller;

import boardifier.control.ActionFactory;
import boardifier.control.Controller;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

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
    private DiceModel dice;

    @BeforeEach
    public void setup() {
        model = mock(Model.class);
        controller = mock(Controller.class);
        stageModel = mock(QuixoStageModel.class);
        grid = mock(DiceGrid.class);
        dice = mock(DiceModel.class);

        when(model.getGameStage()).thenReturn(stageModel);
        when(stageModel.getGrid()).thenReturn(grid);
        when(grid.getElement(anyInt(), anyInt())).thenReturn(dice);
        when(model.getIdPlayer()).thenReturn(0);

        decider = new QuixoDecider1(model, controller);
    }

    @Test
    public void testDecideWithoutAlignment() {

        List<Point> validCells = new ArrayList<>();
        validCells.add(new Point(0, 0));
        validCells.add(new Point(1, 0));
        when(grid.computeValidCells()).thenReturn(validCells);

        List<int[]> possiblePos = new ArrayList<>();
        possiblePos.add(new int[]{0, 1});
        possiblePos.add(new int[]{0, 2});
        when(grid.possiblePosition(any(), any(), eq(false))).thenReturn(possiblePos);

        ActionList fakePutActions = new ActionList();
        ActionList fakePushActions = new ActionList();
        when(grid.createPushDiceActions(any(), anyInt(), anyInt(), anyInt(), anyInt(), any())).thenReturn(fakePushActions);
        when(model.getIdPlayer()).thenReturn(0);
        mockStaticActionFactory(fakePutActions);

        ActionList result = decider.decide();

        assertNotNull(result);
    }

    @Test
    public void testCheckAlignmentReturnsCorrectCount() {
        List<int[]> line = new ArrayList<>();

        line.add(new int[]{0, 0, 2});
        line.add(new int[]{0, 1, 2});
        line.add(new int[]{0, 2, 2});
        line.add(new int[]{0, 3, 1});
        line.add(new int[]{0, 4, 0});

        when(model.getIdPlayer()).thenReturn(0);

        int result = decider.checkAlignment(line);

        assertEquals(3, result);
    }

    private void mockStaticActionFactory(ActionList list) {
        ActionFactory mockFactory = mock(ActionFactory.class);
        try {
            var actionFactoryClass = ActionFactory.class;
            var method = actionFactoryClass.getDeclaredMethod("generatePutInContainer", Model.class, Object.class, String.class, int.class, int.class);
            method.setAccessible(true);
        } catch (Exception e) {
        }

        Mockito.mockStatic(ActionFactory.class).when(() ->
                        ActionFactory.generatePutInContainer(any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(list);
    }
}

