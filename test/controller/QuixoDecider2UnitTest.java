package controller ;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import boardifier.model.Model;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;

import static org.mockito.Mockito.*;

public class QuixoDecider2UnitTest {
    private static DiceGrid grid ;
    private static QuixoController controller ;
    private static Model model ;
    private static QuixoDecider2 decider ;

    @BeforeAll
    public static void setUp() {
        model = mock(Model.class) ;
        controller = mock(QuixoController.class) ;
        grid = mock(DiceGrid.class) ;

        decider = new QuixoDecider2(model, controller) ;
    }


    @Test
    public void testCountsToScoreNoOpponent() {
        int[] count = {3, 2, 0} ;

        Assertions.assertEquals(180, decider.countsToScore(count)) ;
    }

    @Test
    public void testCountsToScoreWinning() {
        int[] count = {5, 0, 0} ;

        Assertions.assertEquals(10000000, decider.countsToScore(count)) ;
    }

    @Test
    public void testCountsToScore4Empty() {
        int[] count = {4, 1, 0} ;

        Assertions.assertEquals(10320, decider.countsToScore(count));
    }

    @Test
    public void testCountsToScore4Opponent() {
        int[] count = {4, 0, 1} ;

        Assertions.assertEquals(7740, decider.countsToScore(count));
    }

    @Test
    public void testEvaluateLineRow() {
        int[][] grid = {
            {0, 1, 1, 0, 1}, {1, 0, 2, 1, 0}, {2, 2, 0, 1, 2}, {1, 1, 1, 0, 0}, {2, 2, 1, 2, 0}
        } ;

        Assertions.assertEquals(decider.evaluateLines(grid, 0, true), 180) ;
    }

    @Test
    public void testEvaluateLineCol() {
        int[][] grid = {
            {0, 1, 1, 0, 1}, {1, 0, 2, 1, 0}, {2, 2, 0, 1, 2}, {1, 1, 1, 0, 0}, {2, 2, 1, 2, 0}
        } ;

        Assertions.assertEquals(decider.evaluateLines(grid, 0, false), 135) ;
    }

        @Test
    public void testEvaluateDiagonals() {
        int[][] grid = {
            {0, 1, 1, 0, 1}, {1, 0, 2, 1, 0}, {2, 2, 0, 1, 2}, {1, 1, 1, 0, 0}, {2, 2, 1, 2, 0}
        } ;
        
        Assertions.assertEquals(135, decider.evaluateDiagonals(grid, 0)) ;
    }

    @Test
    public void testEvaluateOpponentThreats() {
        int[][] grid = {
            {0, 1, 1, 0, 1}, {1, 0, 2, 1, 0}, {2, 2, 0, 1, 2}, {1, 1, 1, 0, 0}, {2, 2, 1, 2, 0}
        } ;

        Assertions.assertEquals(decider.evaluateOpponentThreats(grid, 0), -135-180-135) ;
    }

    @Test
    public void testCopySimpleGrid() {
        DiceGrid mockGrid = mock(DiceGrid.class);
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                DiceModel dice = mock(DiceModel.class);
                if (x == y) {
                    when(dice.getFace()).thenReturn(DiceModel.Face.X);
                } else if (x == 4 - y) {
                    when(dice.getFace()).thenReturn(DiceModel.Face.O);
                } else {
                    when(dice.getFace()).thenReturn(DiceModel.Face.N);
                }
                when(mockGrid.getElement(y, x)).thenReturn(dice);
            }
        }
        int[][] simple = decider.copySimpleGrid(mockGrid);
        Assertions.assertEquals(1, simple[0][0]);
        Assertions.assertEquals(2, simple[0][4]);
        Assertions.assertEquals(0, simple[0][1]);
    }

    @Test
    public void testApplySimpleMoveHorizontalRight() {
        int[][] grid = {
            {1, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0}
        };
        decider.applySimpleMove(grid, 0, 0, 4, 0, 1);
        Assertions.assertEquals(1, grid[0][4]);
        Assertions.assertEquals(0, grid[0][0]);
    }

    @Test
    public void testApplySimpleMoveVerticalDown() {
        int[][] grid = {
            {1, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0}
        };
        decider.applySimpleMove(grid, 0, 0, 0, 4, 1);
        Assertions.assertEquals(1, grid[4][0]);
        Assertions.assertEquals(0, grid[0][0]);
    }

    @Test
    public void testApplySimpleMoveHorizontalLeft() {
        int[][] grid = {
            {0, 0, 0, 0, 1},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0}
        };
        decider.applySimpleMove(grid, 4, 0, 0, 0, 1);
        Assertions.assertEquals(1, grid[0][0]);
        Assertions.assertEquals(0, grid[0][4]);
    }

    @Test
    public void testApplySimpleMoveVerticalUp() {
        int[][] grid = {
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {0, 0, 0, 0, 0},
            {1, 0, 0, 0, 0}
        };
        decider.applySimpleMove(grid, 0, 4, 0, 0, 1);
        Assertions.assertEquals(1, grid[0][0]);
        Assertions.assertEquals(0, grid[4][0]);
    }

    @Test
    public void testEvaluateStrategicControl() {
        int[][] grid = new int[5][5];
        grid[0][0] = 2; // O_DICE
        grid[0][4] = 2;
        grid[4][0] = 2;
        grid[4][4] = 2;
        int score = decider.evaluateStrategicControl(grid, 1); // playerValue = 1 (X)
        Assertions.assertTrue(score >= 160); // 4 corners * 40
    }

    @Test
    public void testEvaluateExpansion() {
        int[][] grid = new int[5][5];
        grid[0][0] = 0; // Neutral
        grid[0][1] = 2; // O_DICE
        grid[0][2] = 1; // X_DICE
        int score = decider.evaluateExpansion(grid, 0); // playerValue = 0 (N)
        Assertions.assertTrue(score >= 15); // At least one neutral on edge
    }

    @Test
    public void testGetOpponent() {
        Assertions.assertEquals(DiceModel.O_DICE, decider.getOpponent(DiceModel.X_DICE));
        Assertions.assertEquals(DiceModel.X_DICE, decider.getOpponent(DiceModel.O_DICE));
        Assertions.assertEquals(-1, decider.getOpponent(-1));
    }

    @Test
    public void testEvaluate() {
        int[][] grid = {
            {1, 1, 1, 1, 1},
            {0, 0, 0, 0, 0},
            {2, 2, 2, 2, 2},
            {0, 0, 0, 0, 0},
            {1, 2, 1, 2, 1}
        };
        int score = decider.evaluate(grid, 1); // playerValue = 1 (X)
        // On vérifie simplement que la méthode retourne un score (pas d'exception)
        Assertions.assertTrue(Integer.class.isInstance(score));
    }

    
}