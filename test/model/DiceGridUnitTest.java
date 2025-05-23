package model;

import boardifier.control.ActionPlayer;
import boardifier.model.GameElement;
import boardifier.model.GameStageModel;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import controller.QuixoController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DiceGridUnitTest {

    DiceGrid diceGrid;
    GameStageModel mockStage;

    @BeforeEach
    public void setUp() {
        mockStage = mock(GameStageModel.class);
        diceGrid = new DiceGrid(0, 0, mockStage);
    }

    @Test
    public void testPossiblePosition() {
        GameElement fakeDice = mock(GameElement.class);
        int[] position = {2, 2};

        List<int[]> expected = Arrays.asList(
                new int[]{0, 2},
                new int[]{4, 2},
                new int[]{2, 0},
                new int[]{2, 4}
        );

        List<int[]> result = diceGrid.possiblePosition(fakeDice, position, false);

        assertEquals(4, result.size());

        for (int[] pos : expected) {
            boolean found = false;
            for (int[] r : result) {
                if (Arrays.equals(pos, r)) {
                    found = true;
                    break;
                }
            }
            assertTrue(found);
        }
    }

    @Test
    public void testSetValidCells() {
        DiceGrid spyGrid = spy(new DiceGrid(0, 0, mockStage));

        List<Point> validPoints = new ArrayList<>();
        validPoints.add(new Point(1, 1));
        validPoints.add(new Point(2, 3));

        doReturn(validPoints).when(spyGrid).computeValidCells();

        spyGrid.setValidCells();

        boolean[][] reachable = spyGrid.getReachableCells();

        assertTrue(reachable[1][1]);
        assertTrue(reachable[2][3]);
    }

    @Test
    public void testPushDice() {
        DiceModel dice = mock(DiceModel.class);
        QuixoController controller = mock(QuixoController.class);
        ActionList actionList = mock(ActionList.class);
        Model model = mock(Model.class);

        when(controller.getModel()).thenReturn(model);

        DiceGrid spyGrid = spy(new DiceGrid(0, 0, mockStage));

        doReturn(actionList).when(spyGrid).createPushDiceActions(any(), anyInt(), anyInt(), anyInt(), anyInt(), any());
        doNothing().when(actionList).setDoEndOfTurn(true);

        ActionPlayer player = mock(ActionPlayer.class);

        spyGrid.pushDice(dice, 0, 0, 1, 1, controller);

        verify(spyGrid).createPushDiceActions(dice, 0, 0, 1, 1, controller);
        verify(actionList).setDoEndOfTurn(true);
    }

    @Test
    public void testChangeColor() {
        DiceGrid grid = spy(new DiceGrid(0, 0, mockStage));

        DiceModel dice1 = mock(DiceModel.class);
        DiceModel dice2 = mock(DiceModel.class);

        doReturn(dice1).when(grid).getElement(0, 0);
        doReturn(dice2).when(grid).getElement(1, 1);

        List<int[]> positions = new ArrayList<>();
        positions.add(new int[]{0, 0});
        positions.add(new int[]{1, 1});

        grid.changeColor(true, positions);

        verify(dice1).setJouable(true);
        verify(dice2).setJouable(true);
    }
}
