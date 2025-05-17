package model;

import boardifier.model.GameStageModel;
import boardifier.model.TextElement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class QuixoStageFactoryUnitTest {

    private QuixoStageModel stageModel;
    private QuixoStageFactory factory;

    @BeforeEach
    public void setUp() {
        stageModel = Mockito.mock(QuixoStageModel.class);
        when(stageModel.getCurrentPlayerName()).thenReturn("Joueur1");
        factory = new QuixoStageFactory(stageModel);
    }

    @Test
    public void testSetup_CreationElements() {
        factory.setup();

        verify(stageModel, times(1)).setPlayerName(any(TextElement.class));
        verify(stageModel, times(1)).setGrid(any(DiceGrid.class));
        verify(stageModel, times(1)).setDices(argThat(dices -> dices != null && dices.length == 25));
    }
}
