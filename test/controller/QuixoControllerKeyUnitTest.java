package controller;

import javafx.scene.Node;
import model.GameConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import boardifier.control.Controller;
import boardifier.model.Model;
import boardifier.model.Player;
import boardifier.view.View;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;
import model.QuixoStageModel;

public class QuixoControllerKeyUnitTest {
    private Model model;
    private View view;
    private QuixoController quixoController;
    private Player humanPlayer;
    private Player botPlayer;
    private QuixoStageModel stageModel;
    private QuixoControllerKey controllerKey;

    @BeforeEach
    public void setUp() {
        model = Mockito.mock(Model.class);
        view = Mockito.mock(View.class);
        quixoController = Mockito.mock(QuixoController.class);
        humanPlayer = Mockito.mock(Player.class);
        botPlayer = Mockito.mock(Player.class);
        stageModel = Mockito.mock(QuixoStageModel.class);

        when(humanPlayer.getType()).thenReturn(Player.HUMAN);
        when(botPlayer.getType()).thenReturn(Player.COMPUTER);
        when(model.getGameStage()).thenReturn(stageModel);

        controllerKey = spy(new QuixoControllerKey(model, view, quixoController));
    }

    private KeyEvent createKeyEvent(KeyCode keyCode) {
        return new KeyEvent(
                KeyEvent.KEY_PRESSED, "", "", keyCode, false, false, false, false
        );
    }

    /*
    @Test
    public void testHandleHelpKey() {
        KeyEvent keyEvent = Mockito.mock(KeyEvent.class);
        when(model.isCaptureKeyEvent()).thenReturn(true);
        when(keyEvent.getCode()).thenReturn(KeyCode.H);

        controllerKey.handle(keyEvent);

        verify(model, never()).getCurrentPlayer();
    }

    @Test
    public void testHandleRestartKey() {
        KeyEvent keyEvent = Mockito.mock(KeyEvent.class);
        when(model.isCaptureKeyEvent()).thenReturn(true);
        when(keyEvent.getCode()).thenReturn(KeyCode.R);

        controllerKey.handle(keyEvent);

        verify(model, never()).getCurrentPlayer();
    }

    @Test
    public void testHandleWhenCaptureKeyEventFalse() {
        KeyEvent keyEvent = Mockito.mock(KeyEvent.class);
        when(model.isCaptureKeyEvent()).thenReturn(false);
        when(keyEvent.getCode()).thenReturn(KeyCode.Q);

        controllerKey.handle(keyEvent);

        verify(model, never()).getCurrentPlayer();
        verify(keyEvent, never()).getCode();
    }

    @Test
    public void testHandleQuitKeyWithHumanPlayer() {
        KeyEvent keyEvent = Mockito.mock(KeyEvent.class);
        when(model.isCaptureKeyEvent()).thenReturn(true);
        when(model.getCurrentPlayer()).thenReturn(humanPlayer);
        when(keyEvent.getCode()).thenReturn(KeyCode.Q);

        controllerKey.handle(keyEvent);

        verify(model).getCurrentPlayer();
    }

    @Test
    public void testHandleSpaceKeyWithHumanPlayer() {
        KeyEvent keyEvent = Mockito.mock(KeyEvent.class);
        when(model.isCaptureKeyEvent()).thenReturn(true);
        when(model.getCurrentPlayer()).thenReturn(humanPlayer);
        when(keyEvent.getCode()).thenReturn(KeyCode.SPACE);

        controllerKey.handle(keyEvent);

        verify(model).getCurrentPlayer();
        verify(model).getGameStage();
    }

    @Test
    public void testHandleQuitKeyWithBotPlayer() {
        KeyEvent keyEvent = Mockito.mock(KeyEvent.class);
        when(model.isCaptureKeyEvent()).thenReturn(true);
        when(model.getCurrentPlayer()).thenReturn(botPlayer);
        when(keyEvent.getCode()).thenReturn(KeyCode.Q);

        controllerKey.handle(keyEvent);

        verify(model).getCurrentPlayer();
        verify(model, never()).getGameStage();
    }

    @Test
    public void testHandleSpaceKeyWithBotPlayer() {
        KeyEvent keyEvent = Mockito.mock(KeyEvent.class);
        when(model.isCaptureKeyEvent()).thenReturn(true);
        when(model.getCurrentPlayer()).thenReturn(botPlayer);
        when(keyEvent.getCode()).thenReturn(KeyCode.SPACE);

        controllerKey.handle(keyEvent);

        verify(model).getCurrentPlayer();
        verify(model, never()).getGameStage();
    }

    @Test
    public void testHandleUnknownKey() {
        KeyEvent keyEvent = Mockito.mock(KeyEvent.class);
        when(model.isCaptureKeyEvent()).thenReturn(true);
        when(model.getCurrentPlayer()).thenReturn(humanPlayer);
        when(keyEvent.getCode()).thenReturn(KeyCode.A);

        controllerKey.handle(keyEvent);

        verify(model).getCurrentPlayer();
        verify(model, never()).getGameStage();
    }

    @Test
    public void testDisplayHelp() {
        controllerKey.displayHelp();
    }

    @Test
    public void testHandleRestartRequestWithConfig() {
        GameConfig gameConfig = Mockito.mock(GameConfig.class);
        when(gameConfig.isConfigured()).thenReturn(true);
        when(quixoController.getGameConfig()).thenReturn(gameConfig);

        controllerKey.handleRestartRequest();

        verify(quixoController).getGameConfig();
        verify(gameConfig).isConfigured();
        verify(quixoController).restartGame();
    }

    @Test
    public void testHandleRestartRequestWithoutConfig() {
        when(quixoController.getGameConfig()).thenReturn(null);

        controllerKey.handleRestartRequest();

        verify(quixoController).getGameConfig();
        verify(quixoController, never()).restartGame();
    }

    @Test
    public void testHandleRestartRequestWithUnconfiguredConfig() {
        GameConfig gameConfig = Mockito.mock(GameConfig.class);
        when(gameConfig.isConfigured()).thenReturn(false);
        when(quixoController.getGameConfig()).thenReturn(gameConfig);

        controllerKey.handleRestartRequest();

        verify(quixoController).getGameConfig();
        verify(gameConfig).isConfigured();
        verify(quixoController, never()).restartGame();
    }

    @Test
    public void testHandleQuitRequest() {
        controllerKey.handleQuitRequest();
    }

    @Test
    public void testHandleSpaceKeyStateSelectDice() {
        when(stageModel.getState()).thenReturn(QuixoStageModel.STATE_SELECTDICE);

        controllerKey.handleSpaceKey(stageModel);

        verify(stageModel).getState();
    }

    @Test
    public void testHandleSpaceKeyStateSelectDest() {
        when(stageModel.getState()).thenReturn(QuixoStageModel.STATE_SELECTDEST);

        controllerKey.handleSpaceKey(stageModel);

        verify(stageModel).getState();
    }

    @Test
    public void testHandleSpaceKeyDefaultState() {
        when(stageModel.getState()).thenReturn(999);

        controllerKey.handleSpaceKey(stageModel);

        verify(stageModel).getState();
    }

     */
}