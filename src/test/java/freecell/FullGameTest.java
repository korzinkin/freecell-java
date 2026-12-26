package freecell;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FullGameTest {

    @Test
    void completeGameFromFixedSeed() {
        Game game = new Game(2026);

        var initialState = game.state();

        String solution = """
                0,2,1 5,1,1 0,8,1 0,9,1 0,3,1
                0,6,1 0,7,1 0,14,1 6,0,2 6,14,1
                8,6,1 3,8,1 3,10,1 3,5,1 3,11,1
                3,13,1 0,13,1 0,5,1 3,5,1 2,3,2
                2,3,1 2,1,1 2,6,1 2,13,1 11,2,1
                4,11,1 4,3,1 4,15,1 5,15,1 1,7,2
                2,3,2 6,2,2 9,2,1 1,9,1 1,4,1
                6,0,1 6,13,1 1,13,1 1,14,1 9,6,1
                7,6,2 7,1,2 7,6,1 7,1,1 7,12,1
                11,12,1 5,12,1 4,12,1 5,3,1 5,12,1
                5,13,1 5,0,1 5,12,1 1,5,3 1,9,1
                1,15,1 3,15,1 7,2,1 7,14,1 3,14,1
                4,15,1 3,15,1 6,14,1 1,13,1 3,14,1
                6,15,1 5,14,1 3,0,4 3,12,1 0,13,1
                4,15,1 0,14,1 6,12,1 2,12,1 5,13,1
                0,13,1 6,15,1 2,15,1 5,12,1 0,12,1
                6,14,1 2,14,1 5,13,1 2,13,1 9,15,1
                0,15,1 4,12,1 0,12,1 8,14,1 2,14,1
                6,13,1 10,15,1
                """;

        String[] moves = solution.strip().split("\\s+");

        for (String line : moves) {
            String[] parts = line.split(",");

            Game.Move move = new Game.Move(
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2])
            );

            assertTrue(game.legal(move), line);
            game.play(move);
        }

        assertTrue(game.won());

        for (int i = 12; i < 16; i++) {
            assertEquals(13, game.state().get(i).size());
        }

        // Отменяем все ходы.
        for (int i = 0; i < moves.length; i++) {
            assertTrue(game.undo());
        }

        assertEquals(initialState, game.state());

        // Повторяем все ходы.
        for (int i = 0; i < moves.length; i++) {
            assertTrue(game.redo());
        }

        assertTrue(game.won());
    }
}