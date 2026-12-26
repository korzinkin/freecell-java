package freecell;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MechanicsBoundaryTest {

    @Test
    void invalidMoveDoesNotChangeState() {
        Game game = new Game(2026);
        var before = game.state();

        assertThrows(IllegalArgumentException.class,
                () -> game.play(new Game.Move(0, 0, 1)));

        assertEquals(before, game.state());
    }

    @Test
    void newMoveClearsRedoHistory() {
        Game game = new Game(2026);

        game.play(new Game.Move(0, 8, 1));
        game.undo();
        game.play(new Game.Move(1, 8, 1));

        assertFalse(game.redo());
    }

    @Test
    void occupiedCellRejectsAnotherCard() {
        Game game = new Game(2026);

        game.play(new Game.Move(0, 8, 1));

        assertFalse(game.legal(new Game.Move(1, 8, 1)));
    }

    @Test
    void fullCellsReduceCapacity() {
        Game game = new Game(2026);

        for (int i = 0; i < 4; i++) {
            game.play(new Game.Move(i, 8 + i, 1));
        }

        assertEquals(1, game.capacity(0));
    }
}