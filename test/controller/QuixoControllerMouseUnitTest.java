package controller;

import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.model.*;
import javafx.scene.layout.Pane;
import model.DiceGrid;
import model.DiceModel;
import model.QuixoStageModel;
import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import boardifier.view.View;
import org.mockito.MockitoAnnotations;
import view.DiceLook;

import javax.lang.model.element.Element;
import javafx.scene.input.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;


public class QuixoControllerMouseUnitTest {

    private Model model;
    private View view;
    private QuixoController controller;
    private QuixoStageModel stageModel;
    private DiceGrid diceGrid;
    private DiceModel diceModel;
    private Player player;
    private Pane pane;

    private QuixoControllerMouse quixoControllerMouse;

    @BeforeEach
    public void setUp() {
        model = Mockito.mock(Model.class);
        view = Mockito.mock(View.class);
        controller = Mockito.mock(QuixoController.class);
        stageModel = Mockito.mock(QuixoStageModel.class);
        diceGrid = Mockito.mock(DiceGrid.class);
        diceModel = Mockito.mock(DiceModel.class);
        player = Mockito.mock(Player.class);
        pane = Mockito.mock(Pane.class);

        when(model.getCurrentPlayer()).thenReturn(player);
        when(player.getType()).thenReturn(Player.HUMAN);
        when(model.isCaptureMouseEvent()).thenReturn(true);
        when(model.getGameStage()).thenReturn(stageModel);
        when(stageModel.getGrid()).thenReturn(diceGrid);

        quixoControllerMouse = new QuixoControllerMouse(model, view, controller);
    }

    @Test
    public void testResetSelection() {
        quixoControllerMouse.selectedDice = diceModel;
        quixoControllerMouse.selectedDiceCoords = new int[]{1, 2};
        quixoControllerMouse.validDestinations = Arrays.asList(new int[]{3, 4});

        quixoControllerMouse.resetSelection();

        Assertions.assertNull(quixoControllerMouse.selectedDice);
        Assertions.assertNull(quixoControllerMouse.selectedDiceCoords);
        Assertions.assertNull(quixoControllerMouse.validDestinations);
    }

    @Test
    public void testIsValidDestinationNullValidDest() {
        quixoControllerMouse.validDestinations = null;
        int[] coords = {0, 0};

        Assertions.assertFalse(quixoControllerMouse.isValidDestination(coords));
    }

    @Test
    public void testIsValidDestinationNullCoords() {
        quixoControllerMouse.validDestinations = new ArrayList<>();
        quixoControllerMouse.validDestinations.add(new int[]{0, 4});
        quixoControllerMouse.validDestinations.add(new int[]{4, 0});

        int[] coords = null;

        Assertions.assertFalse(quixoControllerMouse.isValidDestination(coords));
    }

    @Test
    public void testIsValidDestinationCoordsNotInValidDest() {
        quixoControllerMouse.validDestinations = new ArrayList<>();
        quixoControllerMouse.validDestinations.add(new int[]{0, 4});
        quixoControllerMouse.validDestinations.add(new int[]{4, 0});

        int[] coords = {0, 0};

        Assertions.assertFalse(quixoControllerMouse.isValidDestination(coords));
    }

    @Test
    public void testIsValidDestinationCoordsInValidDest() {
        quixoControllerMouse.validDestinations = new ArrayList<>();
        quixoControllerMouse.validDestinations.add(new int[]{0, 0});
        quixoControllerMouse.validDestinations.add(new int[]{4, 0});

        int[] coords = {0, 0};

        Assertions.assertTrue(quixoControllerMouse.isValidDestination(coords));
    }

    @Test
    public void testDontFindDiceCoordinates(){
        when(diceGrid.getElement(anyInt(), anyInt())).thenReturn(null);

        Assertions.assertNull(quixoControllerMouse.findDiceCoordinates(diceModel, diceGrid));
    }

    @Test
    public void testFindDiceCoordinates(){
        when(diceGrid.getElement(anyInt(), anyInt())).thenReturn(null);
        when(diceGrid.getElement(2, 1)).thenReturn(diceModel);

        int[] result = quixoControllerMouse.findDiceCoordinates(diceModel, diceGrid);

        Assertions.assertArrayEquals(new int[]{1, 2}, result);
    }

    @Test
    public void testExecuteMoveToDestinationNullDice(){
        int[] destCoords = {0, 0};
        quixoControllerMouse.selectedDice = null;
        quixoControllerMouse.selectedDiceCoords = new int[]{1, 1};

        DiceModel[] diceArray = new DiceModel[0];
        when(stageModel.getDices()).thenReturn(diceArray);

        quixoControllerMouse.executeMoveToDestination(destCoords, diceGrid, stageModel);

        verify(diceGrid, times(1)).pushDice(null, 1, 1, 0, 0, controller);
        verify(stageModel, times(1)).setState(QuixoStageModel.STATE_SELECTDICE);
    }

    @Test
    public void testExecuteMoveToDestination(){
        int[] destCoords = {0, 0};
        DiceModel selectedDice = mock(DiceModel.class);
        quixoControllerMouse.selectedDice = selectedDice;
        quixoControllerMouse.selectedDiceCoords = new int[]{1, 1};

        when(stageModel.getDices()).thenReturn(new DiceModel[0]);

        quixoControllerMouse.executeMoveToDestination(destCoords, diceGrid, stageModel);

        verify(diceGrid, times(1)).pushDice(selectedDice, 1, 1, 0, 0, controller);
        verify(selectedDice, times(1)).setVisible(true);
        verify(stageModel, times(1)).setState(QuixoStageModel.STATE_SELECTDICE);
    }

    @Test
    public void testHandleDestinationSelection(){
        GameElement ge1 = new DiceModel(stageModel);
        GameElement ge2 = new DiceModel(stageModel);

        List<GameElement> elements = new ArrayList<>();
        elements.add(ge1);
        elements.add(ge1);
        elements.add(ge2);

        int[] res1 = {0, 0};
        int[] res2 = {0, 0};

        when(diceGrid.getElement(0, 0)).thenReturn((DiceModel)ge1, null, (DiceModel)ge2);
        when(stageModel.getDices()).thenReturn(new DiceModel[]{});

        quixoControllerMouse.validDestinations = Arrays.asList(res2);
        quixoControllerMouse.selectedDice = (DiceModel)ge2;
        quixoControllerMouse.selectedDiceCoords = new int[]{0, 0};

        quixoControllerMouse.handleDestinationSelection(elements, diceGrid, stageModel);

        verify(diceGrid, times(1)).pushDice((DiceModel)ge2, 0, 0, 0, 0, controller);
        verify(stageModel, times(1)).setState(QuixoStageModel.STATE_SELECTDICE);
    }

    @Test
    public void testShowPlayableDice() {
        DiceModel[] dices = {diceModel};
        DiceLook diceLook = mock(DiceLook.class);

        when(stageModel.getDices()).thenReturn(dices);
        when(view.getElementLook(diceModel)).thenReturn(diceLook);

        quixoControllerMouse.showPlayableDice(stageModel);

        verify(diceGrid, times(1)).setValidCells();
        verify(diceLook, times(1)).changePlayable();
    }

    @Test
    public void testClearDicePreviewWithCurrentPreview() {
        DiceModel[] dices = {diceModel};
        DiceLook diceLook = mock(DiceLook.class);

        quixoControllerMouse.currentlyPreviewedDice = diceModel;
        quixoControllerMouse.currentlyPreviewedCoords = new int[]{0, 0};

        when(stageModel.getDices()).thenReturn(dices);
        when(view.getElementLook(diceModel)).thenReturn(diceLook);

        quixoControllerMouse.clearDicePreview(stageModel);

        verify(diceModel, times(1)).setDestSelect(false);
        verify(diceModel, times(1)).setSelect(false);
        verify(diceLook, times(1)).updateDisplay();
        Assertions.assertNull(quixoControllerMouse.currentlyPreviewedDice);
        Assertions.assertNull(quixoControllerMouse.currentlyPreviewedCoords);
    }

    @Test
    public void testClearDicePreviewWithoutCurrentPreview() {
        quixoControllerMouse.currentlyPreviewedDice = null;

        quixoControllerMouse.clearDicePreview(stageModel);

        verify(stageModel, never()).getDices();
    }

    @Test
    public void testConfirmDiceSelection() {
        int[] coords = {0, 0};
        List<int[]> validDest = Arrays.asList(new int[]{1, 2});
        DiceModel[] dices = {diceModel};
        DiceLook diceLook = mock(DiceLook.class);

        when(diceGrid.possiblePosition(diceModel, coords, true)).thenReturn(validDest);
        when(stageModel.getDices()).thenReturn(dices);
        when(view.getElementLook(diceModel)).thenReturn(diceLook);
        when(diceGrid.getElement(2, 1)).thenReturn(diceModel);

        quixoControllerMouse.confirmDiceSelection(diceModel, coords, diceGrid, stageModel);

        Assertions.assertEquals(diceModel, quixoControllerMouse.selectedDice);
        Assertions.assertArrayEquals(coords, quixoControllerMouse.selectedDiceCoords);
        Assertions.assertEquals(validDest, quixoControllerMouse.validDestinations);
        verify(diceModel, times(1)).setVisible(false);
        verify(diceModel, times(1)).setJouable(true);
        verify(stageModel, times(1)).setState(QuixoStageModel.STATE_SELECTDEST);
        Assertions.assertNull(quixoControllerMouse.currentlyPreviewedDice);
        Assertions.assertNull(quixoControllerMouse.currentlyPreviewedCoords);
    }

    @Test
    public void testPreviewDiceSelection() {
        int[] coords = {0, 0};
        List<int[]> previewDest = Arrays.asList(new int[]{1, 2});
        DiceModel[] dices = {diceModel};
        DiceModel destDice = mock(DiceModel.class);
        DiceLook diceLook = mock(DiceLook.class);
        DiceLook destDiceLook = mock(DiceLook.class);

        when(diceGrid.possiblePosition(diceModel, coords, false)).thenReturn(previewDest);
        when(stageModel.getDices()).thenReturn(dices);
        when(view.getElementLook(diceModel)).thenReturn(diceLook);
        when(view.getElementLook(destDice)).thenReturn(destDiceLook);
        when(diceGrid.getElement(2, 1)).thenReturn(destDice);

        quixoControllerMouse.previewDiceSelection(diceModel, coords, diceGrid, stageModel);

        Assertions.assertEquals(diceModel, quixoControllerMouse.currentlyPreviewedDice);
        Assertions.assertArrayEquals(coords, quixoControllerMouse.currentlyPreviewedCoords);
        verify(diceModel, times(1)).setSelect(true);
        verify(destDice, times(1)).setDestSelect(true);
        verify(diceLook, times(2)).updateDisplay();
        verify(destDiceLook, times(1)).updateDisplay();
    }


    @Test
    public void testNoEventHandle(){
        when(model.isCaptureMouseEvent()).thenReturn(false);
        javafx.scene.input.MouseEvent mouseEvent = mock(javafx.scene.input.MouseEvent.class);
        quixoControllerMouse.handle(mouseEvent);
        verify(model, never()).getCurrentPlayer();
    }

    @Test
    public void testComputerHandle(){
        javafx.scene.input.MouseEvent mouseEvent = mock(javafx.scene.input.MouseEvent.class);
        when(model.isCaptureMouseEvent()).thenReturn(true);
        when(player.getType()).thenReturn(Player.COMPUTER);

        quixoControllerMouse.handle(mouseEvent);

        verify(mouseEvent, never()).getSceneX();
    }

    /*
    @Test
    public void testSelectedDiceHandle(){
        QuixoControllerMouse spyController = spy(quixoControllerMouse);
        javafx.scene.input.MouseEvent mouseEvent = mock(javafx.scene.input.MouseEvent.class);
        Coord2D clic = mock(Coord2D.class);
        List<GameElement> elements = new ArrayList<>();

        when(model.isCaptureMouseEvent()).thenReturn(true);
        when(player.getType()).thenReturn(Player.HUMAN);
        when(stageModel.getState()).thenReturn(QuixoStageModel.STATE_SELECTDICE);
        when(mouseEvent.getSceneX()).thenReturn(100.0);
        when(mouseEvent.getSceneY()).thenReturn(200.0);
        when(controller.elementsAt(any(Coord2D.class))).thenReturn(elements);

        doNothing().when(spyController).handleDiceSelectionWithPreview(any(MouseEvent.class),eq(elements), eq(diceGrid), eq(stageModel));

        spyController.handle(mouseEvent);

        verify(spyController, times(1)).handleDiceSelectionWithPreview(any(MouseEvent.class),eq(elements), eq(diceGrid), eq(stageModel));
        verify(spyController, never()).handleDestinationSelection(any(), any(), any());
    }

    @Test
    public void testSelectedDestHandle(){
        QuixoControllerMouse spyController = spy(quixoControllerMouse);
        javafx.scene.input.MouseEvent mouseEvent = mock(javafx.scene.input.MouseEvent.class);
        List<GameElement> elements = new ArrayList<>();

        when(model.isCaptureMouseEvent()).thenReturn(true);
        when(player.getType()).thenReturn(Player.HUMAN);
        when(stageModel.getState()).thenReturn(QuixoStageModel.STATE_SELECTDEST);
        when(mouseEvent.getSceneX()).thenReturn(100.0);
        when(mouseEvent.getSceneY()).thenReturn(200.0);
        when(controller.elementsAt(any(Coord2D.class))).thenReturn(elements);

        doNothing().when(spyController).handleDestinationSelection(eq(elements), eq(diceGrid), eq(stageModel));

        spyController.handle(mouseEvent);

        verify(spyController, never()).handleDiceSelectionWithPreview(any(), any(), any(),any());
        verify(spyController, times(1)).handleDestinationSelection(eq(elements), eq(diceGrid), eq(stageModel));
    }


/*
    @Test
    public void testHandleDiceSelectionWithPreviewRightClickConfirmValid() {
        MouseEvent mouseEvent = mock(MouseEvent.class);
        List<GameElement> elements = Arrays.asList(diceModel);
        DiceLook diceLook = mock(DiceLook.class);
        int[] coords = {0, 0};
        List<int[]> validDest = List.of(new int[]{1, 0});

        // Préparation du contexte
        quixoControllerMouse.currentlyPreviewedDice = diceModel;
        when(mouseEvent.isSecondaryButtonDown()).thenReturn(true);
        when(controller.isPlayable(any())).thenReturn(true);

        // Simuler la position du dé sur la grille
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                when(diceGrid.getElement(i, j)).thenReturn(i == 0 && j == 0 ? diceModel : null);
            }
        }

        when(view.getElementLook(diceModel)).thenReturn(diceLook);
        when(stageModel.getDices()).thenReturn(new DiceModel[]{diceModel});
        when(diceGrid.possiblePosition(diceModel, coords, true)).thenReturn(validDest);

        // Appel de la méthode
        quixoControllerMouse.handleDiceSelectionWithPreview(mouseEvent, elements, diceGrid, stageModel);

        // Vérifications
        verify(diceModel).setVisible(false);
        verify(diceModel).setJouable(true);
        verify(stageModel).setState(QuixoStageModel.STATE_SELECTDEST);
        Assertions.assertEquals(diceModel, quixoControllerMouse.selectedDice);
        Assertions.assertArrayEquals(coords, quixoControllerMouse.selectedDiceCoords);
    }


    @Test
    public void testHandleDiceSelectionWithPreviewRightClickConfirm() {
        javafx.scene.input.MouseEvent mouseEvent = mock(javafx.scene.input.MouseEvent.class);
        List<GameElement> elements = Arrays.asList(diceModel);
        int[] coords = {0, 0};

        quixoControllerMouse.currentlyPreviewedDice = diceModel;
        when(mouseEvent.isSecondaryButtonDown()).thenReturn(null);
        when(controller.isPlayable(any(int[].class))).thenReturn(true);

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                when(diceGrid.getElement(i, j)).thenReturn(i == 0 && j == 0 ? diceModel : null);
            }
        }

        when(diceGrid.possiblePosition(diceModel, coords, true)).thenReturn(new ArrayList<>());
        when(stageModel.getDices()).thenReturn(new DiceModel[]{diceModel});
        when(view.getElementLook(diceModel)).thenReturn(mock(DiceLook.class));

        quixoControllerMouse.handleDiceSelectionWithPreview(mouseEvent, elements, diceGrid, stageModel);

        verify(diceModel, never()).setVisible(false);
        verify(stageModel, never()).setState(QuixoStageModel.STATE_SELECTDEST);
    }

    @Test
    public void testHandleDiceSelectionWithPreviewLeftClickDeselect() {
        javafx.scene.input.MouseEvent mouseEvent = mock(javafx.scene.input.MouseEvent.class);
        List<GameElement> elements = Arrays.asList(diceModel);

        quixoControllerMouse.currentlyPreviewedDice = diceModel;
        when(mouseEvent.isSecondaryButtonDown()).thenReturn(null);
        when(controller.isPlayable(any(int[].class))).thenReturn(true);

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                when(diceGrid.getElement(i, j)).thenReturn(i == 0 && j == 0 ? diceModel : null);
            }
        }

        when(stageModel.getDices()).thenReturn(new DiceModel[]{});

        quixoControllerMouse.handleDiceSelectionWithPreview(mouseEvent, elements, diceGrid, stageModel);

        verify(stageModel, times(2)).getDices();
    }

    @Test
    public void testHandleDiceSelectionWithPreviewLeftClickPreview() {
        javafx.scene.input.MouseEvent mouseEvent = mock(javafx.scene.input.MouseEvent.class);
        List<GameElement> elements = Arrays.asList(diceModel);

        quixoControllerMouse.currentlyPreviewedDice = null;
        when(mouseEvent.isSecondaryButtonDown()).thenReturn(false);
        when(controller.isPlayable(any(int[].class))).thenReturn(true);

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                when(diceGrid.getElement(i, j)).thenReturn(i == 0 && j == 0 ? diceModel : null);
            }
        }

        when(diceGrid.possiblePosition(diceModel, new int[]{0, 0}, false)).thenReturn(new ArrayList<>());
        when(stageModel.getDices()).thenReturn(new DiceModel[]{});

        quixoControllerMouse.handleDiceSelectionWithPreview(mouseEvent, elements, diceGrid, stageModel);

        verify(diceGrid, times(1)).possiblePosition(diceModel, new int[]{0, 0}, false);
    }
    /*

    @Test
    public void testHandleDiceSelectionWithPreviewLeftClickPreview() {
        QuixoControllerMouse spyController = spy(quixoControllerMouse);
        javafx.scene.input.MouseEvent mouseEvent = mock(javafx.scene.input.MouseEvent.class);
        List<GameElement> elements = Arrays.asList(diceModel);
        int[] coords = {0, 0};

        spyController.currentlyPreviewedDice = null;
        when(mouseEvent.isSecondaryButtonDown()).thenReturn(false);
        when(controller.isPlayable(coords)).thenReturn(true);
        doReturn(coords).when(spyController).findDiceCoordinates(diceModel, diceGrid);
        doNothing().when(spyController).previewDiceSelection(diceModel, coords, diceGrid, stageModel);

        spyController.handleDiceSelectionWithPreview(mouseEvent, elements, diceGrid, stageModel);

        verify(spyController, times(1)).previewDiceSelection(diceModel, coords, diceGrid, stageModel);
    }

    @Test
    public void testHandleDiceSelectionWithPreviewNotPlayable() {
        QuixoControllerMouse spyController = spy(quixoControllerMouse);
        javafx.scene.input.MouseEvent mouseEvent = mock(javafx.scene.input.MouseEvent.class);
        List<GameElement> elements = Arrays.asList(diceModel);
        int[] coords = {0, 0};

        when(mouseEvent.isSecondaryButtonDown()).thenReturn(false);
        when(controller.isPlayable(coords)).thenReturn(false);
        doReturn(coords).when(spyController).findDiceCoordinates(diceModel, diceGrid);
        doNothing().when(spyController).clearDicePreview(stageModel);
        doNothing().when(spyController).showPlayableDice(stageModel);

        spyController.handleDiceSelectionWithPreview(mouseEvent, elements, diceGrid, stageModel);

        verify(spyController, times(1)).clearDicePreview(stageModel);
        verify(spyController, times(1)).showPlayableDice(stageModel);
    }

*/
/*

*/
}
