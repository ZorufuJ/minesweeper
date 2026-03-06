package ru.egus.minesweeper;

import org.junit.jupiter.api.Test;
import ru.egus.minesweeper.dto.GameInfoResponse;
import ru.egus.minesweeper.exception.GameException;
import ru.egus.minesweeper.model.Game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class GameTest {

    @Test
    void shouldCreateGame() {
        Game game = new Game(10, 10, 10);

        assertThat(game.getGameId()).isNotNull();
    }

    @Test
    void shouldRevealCell() {
        Game game = new Game(5, 5, 1);

        GameInfoResponse response = game.makeMove(0, 0);

        String cell = response.getField().get(0).get(0);
        assertThat(cell).isNotEqualTo(" ");
    }

    @Test
    void shouldThrowExceptionWhenOpeningSameCell() {
        Game game = new Game(5, 5, 1);

        game.makeMove(0, 0);

        assertThrows(GameException.class, () -> {
            game.makeMove(0, 0);
        });
    }

    @Test
    void shouldLoseWhenMineOpened() {
        Game game = new Game(3, 3, 0);

        game.getMines()[1][1] = true;

        GameInfoResponse response = game.makeMove(1, 1);

        assertThat(response.getCompleted()).isTrue();
        assertThat(game.isLost()).isTrue();
    }

    @Test
    void shouldWinGame() {
        Game game = new Game(3, 3, 0);

        GameInfoResponse response = game.makeMove(0, 0);

        assertThat(response.getCompleted()).isTrue();
        assertThat(game.isLost()).isFalse();
    }

    @Test
    void shouldNotAllowMoveAfterGameCompleted() {
        Game game = new Game(3, 3, 0);

        game.makeMove(0, 0);

        assertThrows(GameException.class, () -> {
            game.makeMove(1, 1);
        });
    }

    @Test
    void shouldThrowExceptionForInvalidCoordinates() {
        Game game = new Game(5, 5, 1);

        assertThrows(GameException.class, () -> {
            game.makeMove(-1, 0);
        });

        assertThrows(GameException.class, () -> {
            game.makeMove(0, 10);
        });
    }

    @Test
    void shouldCountAdjacentMinesCorrectly() {
        Game game = new Game(3, 3, 0);

        game.getMines()[1][1] = true;

        GameInfoResponse response = game.makeMove(0, 0);

        String value = response.getField().get(0).get(0);

        assertThat(value).isEqualTo("1");
    }
}