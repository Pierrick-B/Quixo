package controller ;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.DiceGrid;

import static org.mockito.Mockito.*;

public class QuixoDecider2UnitTest {
    private static DiceGrid grid ;

    @BeforeEach
    public static void setUp() {
        grid = mock(DiceGrid.class) ;
    }

    
}