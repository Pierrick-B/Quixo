package model;
import boardifier.control.StageFactory;
import boardifier.model.*;
import java.util.ArrayList;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import boardifier.model.Model;

public class QuixoStageModelUnitTest {
    private static Model model;
    private static QuixoStageModel stageModel ;

    @BeforeAll
    public static void setUp() {
        Model mockModel = Mockito.mock(Model.class) ;
        stageModel = new QuixoStageModel("Quixo", mockModel) ;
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
}
