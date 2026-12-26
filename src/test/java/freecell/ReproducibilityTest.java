package freecell;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReproducibilityTest {

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 42, 100, 2025, 2026})
    void sameSeedProducesSameGame(int seed) {
        Game first = new Game(seed);
        Game second = new Game(seed);

        assertEquals(first.state(), second.state());

        for (int i = 0; i < 50; i++) {
            assertEquals(first.moves(), second.moves());

            if (first.moves().isEmpty()) {
                break;
            }

            var move = first.moves().get(0);

            first.play(move);
            second.play(move);

            assertEquals(first.state(), second.state());
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 42, 100, 2025, 2026})
    void cardsAreNotLost(int seed) {
        Game game = new Game(seed);

        for (int i = 0; i < 50; i++) {
            if (game.moves().isEmpty()) {
                break;
            }

            game.play(game.moves().get(0));

            assertEquals(52, game.state().stream()
                    .mapToInt(List::size)
                    .sum());

            assertEquals(52, game.state().stream()
                    .flatMap(List::stream)
                    .distinct()
                    .count());
        }
    }
}