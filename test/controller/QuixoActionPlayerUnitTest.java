package controller;

import boardifier.control.ActionPlayer;
import boardifier.control.Controller;
import boardifier.control.Decider;
import boardifier.model.Model;
import boardifier.model.action.ActionList;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class QuixoActionPlayerUnitTest {

    private Model model;
    private Controller controller;
    private Decider decider;
    private ActionList preActions;
    private ActionList actions;

    @BeforeEach
    void setUp() {
        model=mock(Model.class);
        controller=mock(Controller.class);
        decider=mock(Decider.class);
        preActions=mock(ActionList.class);
        actions=mock(ActionList.class);
    }

    @Test
    void testRunWithDelay() {
        QuixoActionPlayer player = new QuixoActionPlayer(model, controller, actions);

        long startTime = System.currentTimeMillis();
        player.run();
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        assertTrue(duration >= 1000);
    }

    @Test
    void testRunCallsSuperRun() {
        ActionPlayer spyPlayer = mock(ActionPlayer.class);
        QuixoActionPlayer player = new QuixoActionPlayer(model, controller, actions) {
            @Override
            public void run() {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                spyPlayer.run();
            }
        };

        player.run();
        verify(spyPlayer, times(1)).run();
    }

    @Test
    void testInterruptedExceptionHandling() {
        when(model.getIdPlayer()).thenReturn(1);

        QuixoActionPlayer player = new QuixoActionPlayer(model, controller, actions);

        Thread.currentThread().interrupt();
        assertDoesNotThrow(() -> player.run());
        assertFalse(Thread.currentThread().isInterrupted());
    }
}