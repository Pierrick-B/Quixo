package controller;

import boardifier.control.Controller;
import boardifier.model.Model;
import boardifier.view.View;
import model.DiceGrid;
import model.DiceModel;
import model.GameConfig;
import model.QuixoStageModel;
import view.DiceLook;
import view.QuixoView;
import view.QuixoRootPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class QuixoControllerActionUnitTest {

    private Model model;
    private QuixoView quixoView;
    private QuixoController control;
    private QuixoRootPane rootPane;

    private QuixoControllerAction quixoControllerAction;

    @BeforeAll
    static void initJavaFX() {
        System.setProperty("testfx.robot", "glass");
        System.setProperty("testfx.headless", "true");
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.text", "t2k");
        System.setProperty("java.awt.headless", "true");
    }

    @BeforeEach
    void setUp() {
        model = mock(Model.class);
        quixoView = mock(QuixoView.class);
        control = mock(QuixoController.class);
        rootPane = mock(QuixoRootPane.class);

        when(quixoView.getMenuNewGame()).thenReturn(null);
        when(quixoView.getMenuIntro()).thenReturn(null);
        when(quixoView.getMenuQuit()).thenReturn(null);
        when(quixoView.getRootPane()).thenReturn(rootPane);

        when(rootPane.getPvpButton()).thenReturn(null);
        when(rootPane.getPlayerVsEasyButton()).thenReturn(null);
        when(rootPane.getPlayerVsHardButton()).thenReturn(null);
        when(rootPane.getEasyVsHardButton()).thenReturn(null);
        when(rootPane.getStartGameButton()).thenReturn(null);

        quixoControllerAction = new QuixoControllerAction(model, quixoView, control);
    }
/*
    @Test
    void testSelectGameMode() {
        GameConfig.GameMode mode = GameConfig.GameMode.PVP;

        doNothing().when(rootPane).updateButtonStyles(mode.toString());
        doNothing().when(rootPane).showPlayerFields(true, true);

        quixoControllerAction.selectGameMode(mode);

        assertEquals(mode, quixoControllerAction.getGameConfig().getGameMode());
        verify(rootPane, times(1)).updateButtonStyles(mode.toString());
        verify(rootPane, times(1)).showPlayerFields(true, true);
    }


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