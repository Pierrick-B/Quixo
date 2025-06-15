package controller;

import boardifier.model.Player;
import controller.QuixoController;
import javafx.scene.text.Text;
import model.DiceGrid;
import model.DiceModel;
import model.GameConfig;
import boardifier.model.Model;
import boardifier.view.View;
import model.QuixoStageModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import view.DiceLook;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class QuixoControllerUnitTest {

    private Model model;
    private View view;
    private QuixoStageModel stageModel;
    private DiceGrid grid;
    private GameConfig config;

    private QuixoController controller;

    @BeforeEach
    public void setup() {
        model = mock(Model.class);
        view = mock(View.class);

        controller = new QuixoController(model, view);

        stageModel = mock(QuixoStageModel.class);
        when(model.getGameStage()).thenReturn(stageModel);

        grid = mock(DiceGrid.class);
        when(stageModel.getGrid()).thenReturn(grid);

        config = mock(GameConfig.class);
        when(config.isConfigured()).thenReturn(true);
        when(config.getGameMode()).thenReturn(GameConfig.GameMode.BOT_VS_BOT);
        controller.setGameConfig(config);
    }

    /*

    @Test
    public void testSetGameConfigWithValidConfig() {
        GameConfig config = mock(GameConfig.class);
        when(config.isConfigured()).thenReturn(true);

        controller.setGameConfig(config);

        assertEquals(config, controller.getGameConfig());
    }

    @Test
    public void testSetGameConfigWithNullConfig() {
        GameConfig oldConfig = controller.getGameConfig();
        controller.setGameConfig(null);
        assertEquals(oldConfig, controller.getGameConfig());
    }

    @Test
    public void testSetGameConfigWithUnconfiguredConfig() {

        when(config.isConfigured()).thenReturn(false);
        GameConfig oldConfig = controller.getGameConfig();

        controller.setGameConfig(config);

        assertEquals(oldConfig, controller.getGameConfig());
    }

    @Test
    public void testResetGameConfig() {
        controller.resetGameConfig();
        assertNotNull(controller.getGameConfig());
    }

    @Test
    public void testIsPlayable() {

        when(model.getGameStage()).thenReturn(stageModel);
        when(stageModel.getGrid()).thenReturn(grid);
        when(grid.canReachCell(anyInt(), anyInt())).thenReturn(true);

        boolean result = controller.isPlayable(new int[]{0, 0});

        assertTrue(result);
        verify(grid).setValidCells();
        verify(grid).canReachCell(0, 0);
    }

    @Test
    public void testSetupPlayersFromConfigPVP() {

        when(config.isConfigured()).thenReturn(true);
        when(config.getGameMode()).thenReturn(GameConfig.GameMode.PVP);
        when(config.getPlayer1Name()).thenReturn("Player1");
        when(config.getPlayer2Name()).thenReturn("Player2");

        List<Player> players = new ArrayList<>();
        when(model.getPlayers()).thenReturn(players);

        controller.setGameConfig(config);

        assertEquals(2, players.size());
    }

    @Test
    public void testEndOfTurnGameOver() {
        DiceModel dice = mock(DiceModel.class);
        DiceLook look = mock(DiceLook.class);
        ArrayList<DiceModel> row = new ArrayList<>();
        row.add(dice);
        ArrayList<ArrayList<DiceModel>> result = new ArrayList<>();
        result.add(row);
        when(stageModel.computePartyResult()).thenReturn(result);
        when(stageModel.getDices()).thenReturn(new DiceModel[]{dice});
        when(view.getElementLook(dice)).thenReturn(look);

        controller.endOfTurn();

        verify(dice).setJouable(false);
        verify(dice).setWin(true);
        verify(look, times(2)).updateDisplay(); // Jouable + Gagnant
    }

    @Test
    public void testMakeBotPlay() {
        Text playerText = mock(Text.class);
        when(stageModel.getPlayerName()).thenReturn(playerText);

        Player easyBot = mock(Player.class);
        when(easyBot.getName()).thenReturn("Easy Bot");
        when(model.getPlayers()).thenReturn(List.of(easyBot));
        when(model.getCurrentPlayer()).thenReturn(easyBot);
        when(stageModel.getDices()).thenReturn(new DiceModel[]{});

        controller.makeBotPlay();

        verify(grid).setValidCells();
    }

    @Test
    public void testRestartGameWithBotVsBot() {
        Text text = mock(Text.class);
        when(stageModel.getPlayerName()).thenReturn(text);
        when(stageModel.getGrid()).thenReturn(grid);
        when(stageModel.getDices()).thenReturn(new DiceModel[]{});

        when(model.getPlayers()).thenReturn(new ArrayList<>());
        when(config.getGameMode()).thenReturn(GameConfig.GameMode.BOT_VS_BOT);

        controller.restartGame();

        verify(stageModel, atLeastOnce()).getDices();
        verify(grid, atLeastOnce()).setValidCells();
    }
    */
}
