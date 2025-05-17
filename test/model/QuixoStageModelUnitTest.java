package model;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.anyInt ;
import static org.mockito.Mockito.clearInvocations;

import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import boardifier.model.Model;

public class QuixoStageModelUnitTest {
    private static Model model;
    private static QuixoStageModel stageModel ;
    private static DiceGrid grid ;

    @BeforeAll
    public static void setUp() {
        model = Mockito.mock(Model.class) ;
        stageModel = new QuixoStageModel("Quixo", model) ;
        grid = Mockito.mock(DiceGrid.class) ;
        stageModel.setGrid(grid);
    }

    @AfterEach
    void tearDown() {
        // Réinitialise les mocks à la fin de chaque test
        clearInvocations(grid, model);
        reset(grid, model);
    }


    @Test
    public void testCheckFaceGood() {
        ArrayList<DiceModel.Face> row = new ArrayList<>() ;
        for (int i = 0 ; i < 5 ; i++)
            row.add(DiceModel.Face.X) ;
        Assertions.assertTrue(stageModel.checkFace(row)) ;
    }

    @Test
    public void testCheckFaceBad() {
        ArrayList<DiceModel.Face> row = new ArrayList<>() ;
        for (int i = 0 ; i < 4 ; i++)
            row.add(DiceModel.Face.X) ;
        row.add(DiceModel.Face.O) ;
        Assertions.assertFalse(stageModel.checkFace(row)) ;
    }

    @Test
    public void testCheckFaceNeutral() {
        ArrayList<DiceModel.Face> row = new ArrayList<>() ;
        for (int i = 0 ; i < 5 ; i++)
            row.add(DiceModel.Face.N) ;
        Assertions.assertFalse(stageModel.checkFace(row)) ;
    }

    @Test
    public void testComputePartyResultRowO() {
        // id = 1 -> face = O
        when(model.getIdPlayer()).thenReturn(1);
        DiceModel.Face face = DiceModel.Face.O;
        DiceModel.Face faceNeutral = DiceModel.Face.N ;


        for (int i = 0 ; i < 5 ; i++) {
            for (int j = 0 ; j < 5 ; j++) {
                DiceModel mockDice = mock(DiceModel.class);
                when(grid.getElement(i, j)).thenReturn(mockDice);
                if (i == 0) {
                    when(mockDice.getFace()).thenReturn(face);
                } else {
                    when(mockDice.getFace()).thenReturn(faceNeutral);
                }
            }
        }

        stageModel.computePartyResult();

        verify(model).setIdWinner(1);
    }

    @Test
    public void testComputePartyResultColX() {
        // id = 0 -> face = X
        when(model.getIdPlayer()).thenReturn(0);
        DiceModel.Face face = DiceModel.Face.X;
        DiceModel.Face faceNeutral = DiceModel.Face.N ;


        for (int i = 0 ; i < 5 ; i++) {
            for (int j = 0 ; j < 5 ; j++) {
                DiceModel mockDice = mock(DiceModel.class);
                when(grid.getElement(i, j)).thenReturn(mockDice);
                if (j == 0) {
                    when(mockDice.getFace()).thenReturn(face);
                } else {
                    when(mockDice.getFace()).thenReturn(faceNeutral);
                }
            }
        }

        stageModel.computePartyResult();

        verify(model).setIdWinner(0);
    }

    @Test
    public void testComputePartyResultDiag1O() {
        // id = 1 -> face = O
        when(model.getIdPlayer()).thenReturn(1);
        DiceModel.Face face = DiceModel.Face.O;
        DiceModel.Face faceNeutral = DiceModel.Face.N ;


        for (int i = 0 ; i < 5 ; i++) {
            for (int j = 0 ; j < 5 ; j++) {
                DiceModel mockDice = mock(DiceModel.class);
                when(grid.getElement(i, j)).thenReturn(mockDice);
                if (i == j) {
                    when(mockDice.getFace()).thenReturn(face);
                } else {
                    when(mockDice.getFace()).thenReturn(faceNeutral);
                }
            }
        }

        stageModel.computePartyResult();

        verify(model).setIdWinner(1);
    }

    @Test
    public void testComputePartyResultDiag2X() {
        // id = 0 -> face = X
        when(model.getIdPlayer()).thenReturn(0);
        DiceModel.Face face = DiceModel.Face.X;
        DiceModel.Face faceNeutral = DiceModel.Face.N ;


        for (int i = 0 ; i < 5 ; i++) {
            for (int j = 0 ; j < 5 ; j++) {
                DiceModel mockDice = mock(DiceModel.class);
                when(grid.getElement(i, j)).thenReturn(mockDice);
                if (i == 4-j) {
                    when(mockDice.getFace()).thenReturn(face);
                } else {
                    when(mockDice.getFace()).thenReturn(faceNeutral);
                }
            }
        }

        stageModel.computePartyResult();

        verify(model).setIdWinner(0);
    }

    @Test
    public void testComputePartyResultFullNeutral() {
        // id = 0 -> face = X
        // when(model.getIdPlayer()).thenReturn(0);
        DiceModel.Face faceNeutral = DiceModel.Face.N ;


        for (int i = 0 ; i < 5 ; i++) {
            for (int j = 0 ; j < 5 ; j++) {
                DiceModel mockDice = mock(DiceModel.class);
                when(grid.getElement(i, j)).thenReturn(mockDice);
                when(mockDice.getFace()).thenReturn(faceNeutral);
            }
        }

        stageModel.computePartyResult();

        verify(model, never()).setIdWinner(anyInt());
    }

}
