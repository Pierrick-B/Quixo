package model;


import boardifier.model.TextElement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

public class QuixoStageFactoryUnitTest {

    QuixoStageModel mockStageModel;
    QuixoStageFactory factory;

    @BeforeEach
    public void setup() {
        mockStageModel = mock(QuixoStageModel.class);
        factory = new QuixoStageFactory(mockStageModel);
    }

    @Test
    public void testSetup() {
        when(mockStageModel.getCurrentPlayerName()).thenReturn("player1");

        doNothing().when(mockStageModel).setPlayerName(any(TextElement.class));
        doNothing().when(mockStageModel).setGrid(any(DiceGrid.class));
        doNothing().when(mockStageModel).setDices(any(DiceModel[].class));

        factory.setup();

        verify(mockStageModel).getCurrentPlayerName();
        verify(mockStageModel).setPlayerName(any(TextElement.class));
        verify(mockStageModel).setGrid(any(DiceGrid.class));

        ArgumentCaptor<DiceModel[]> dicesCaptor = ArgumentCaptor.forClass(DiceModel[].class);
        verify(mockStageModel).setDices(dicesCaptor.capture());

        DiceModel[] dices = dicesCaptor.getValue();
        assertNotNull(dices);
        assertEquals(25, dices.length);

        assertEquals(0, dices[0].getX());
        assertEquals(0, dices[0].getY());
        assertEquals(4, dices[4].getX());
        assertEquals(0, dices[4].getY());
        assertEquals(0, dices[5].getX());
        assertEquals(1, dices[5].getY());
    }
}
