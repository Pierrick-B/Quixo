package controller;

import boardifier.model.GameException;
import boardifier.model.Model;
import controller.QuixoController;
import controller.QuixoControllerAction;
import model.DiceGrid;
import model.DiceModel;
import model.GameConfig;
import model.QuixoStageModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import view.DiceLook;
import view.QuixoRootPane;
import view.QuixoView;

import java.awt.*;
import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class QuixoControllerActionUnitTest {

    private Model model;
    private QuixoView quixoView;
    private QuixoController control;
    private QuixoRootPane rootPane;
    private QuixoStageModel stageModel;
    private DiceGrid grid;
    private DiceModel diceModel;
    private DiceLook diceLook;

    private QuixoControllerAction quixoControllerAction;

    @BeforeEach
    void setUp() {
        model = mock(Model.class);
        quixoView = mock(QuixoView.class);
        control = mock(QuixoController.class);
        rootPane = mock(QuixoRootPane.class);
        stageModel = mock(QuixoStageModel.class);
        grid = mock(DiceGrid.class);
        diceModel = mock(DiceModel.class);
        diceLook = mock(DiceLook.class);

        MenuItem menuNewGame = mock(MenuItem.class);
        MenuItem menuIntro = mock(MenuItem.class);
        MenuItem menuQuit = mock(MenuItem.class);

        when(quixoView.getRootPane()).thenReturn(rootPane);
        quixoControllerAction = new QuixoControllerAction(model, quixoView, control);
    }

    @Test
    void testSelectGameMode() {


        GameConfig.GameMode mode = GameConfig.GameMode.PVP;

        doNothing().when(rootPane).updateButtonStyles(mode.toString());
        doNothing().when(rootPane).showPlayerFields(true,true);

        quixoControllerAction.selectGameMode(mode);

        assertEquals(mode, quixoControllerAction.getGameConfig().getGameMode());
        verify(rootPane,times(1)).updateButtonStyles(mode.toString());
        verify(rootPane,times(1)).showPlayerFields(true, true);
    }
/*
    @Test
    void testStartGameWithConfigNoModeSelected() {
        quixoControllerAction.getGameConfig().setGameMode(null);

        quixoControllerAction.startGameWithConfig();

        try {
            verify(control, never()).startGame();
        } catch (GameException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testStartGameWithConfigPVPMode() throws GameException {
        when(rootPane.getPlayer1Name()).thenReturn("Player1");
        when(rootPane.getPlayer2Name()).thenReturn("Player2");
        when(model.getGameStage()).thenReturn(stageModel);
        when(stageModel.getGrid()).thenReturn(grid);
        when(stageModel.getDices()).thenReturn(new DiceModel[]{diceModel});
        when(quixoView.getElementLook(diceModel)).thenReturn(diceLook);

        quixoControllerAction.selectGameMode(GameConfig.GameMode.PVP);
        quixoControllerAction.startGameWithConfig();

        verify(control).setGameConfig(any(GameConfig.class));
        verify(control).startGame();
        verify(diceModel).setJouable(false);
        verify(diceLook).updateDisplay();
        verify(diceLook).changePlayable();
        verify(grid).setValidCells();
    }

    @Test
    void testStartGameWithConfigPlayerVsEasy() throws GameException {
        when(rootPane.getPlayer1Name()).thenReturn("Player1");
        when(model.getGameStage()).thenReturn(stageModel);
        when(stageModel.getGrid()).thenReturn(grid);
        when(stageModel.getDices()).thenReturn(new DiceModel[]{diceModel});
        when(quixoView.getElementLook(diceModel)).thenReturn(diceLook);

        quixoControllerAction.selectGameMode(GameConfig.GameMode.PLAYER_VS_EASY);
        quixoControllerAction.startGameWithConfig();

        verify(control).startGame();
        verify(diceLook).changePlayable();
    }

    @Test
    void testResetMenuToInitialState() {
        GameConfig oldConfig = quixoControllerAction.getGameConfig();
        oldConfig.setGameMode(GameConfig.GameMode.PVP);

        quixoControllerAction.resetMenuToInitialState();

        assertNotSame(oldConfig, quixoControllerAction.getGameConfig());
        assertNull(quixoControllerAction.getGameConfig().getGameMode());
        verify(control).resetGameConfig();
        verify(rootPane).returnToMainMenu();
    }

    @Test
    void testGetGameConfig() {
        GameConfig config = quixoControllerAction.getGameConfig();

        assertNotNull(config);
        assertSame(config, quixoControllerAction.getGameConfig());
    }

 */
}