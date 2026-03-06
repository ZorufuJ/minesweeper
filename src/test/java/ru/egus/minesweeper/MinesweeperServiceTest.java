package ru.egus.minesweeper;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.egus.minesweeper.dto.GameInfoResponse;
import ru.egus.minesweeper.exception.GameException;
import ru.egus.minesweeper.service.MinesweeperService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class MinesweeperServiceTest {

    @Autowired
    private MinesweeperService service;

    @Test
    void shouldCreateNewGame() {
        GameInfoResponse response = service.createNewGame(10, 10, 10);

        assertThat(response).isNotNull();
        assertThat(response.getGame_id()).isNotNull();
        assertThat(response.getCompleted()).isFalse();
        assertThat(response.getField()).isNotNull();
    }

    @Test
    void shouldMultipleGamesIndependent() {
        GameInfoResponse game1 = service.createNewGame(5, 5, 3);
        GameInfoResponse game2 = service.createNewGame(10, 10, 10);

        assertThat(game1.getGame_id()).isNotEqualTo(game2.getGame_id());
    }

    @Test
    void shouldMakeMove() {
        GameInfoResponse game = service.createNewGame(5, 5, 1);

        GameInfoResponse response = service.makeMove(game.getGame_id(), 0, 0);

        assertThat(game.getGame_id()).isEqualTo(response.getGame_id());
    }

    @Test
    void shouldExceptionTooManyMines() {
        GameException exception = assertThrows(
                GameException.class,
                () -> service.createNewGame(5, 5, 25)
        );

        assertThat(exception).hasMessageContaining("количество мин");
    }

    @Test
    void shouldExceptionMoveInNonexistentGame() {
        UUID fakeId = UUID.randomUUID();

        GameException exception = assertThrows(
                GameException.class,
                () -> service.makeMove(fakeId, 5, 5)
        );

        assertThat(exception).hasMessageContaining("игра не найдена");
    }

    @Test
    void shouldExceptionWidthTooLarge() {
        assertThrows(
                GameException.class,
                () -> service.createNewGame(31, 10, 10)
        );
    }

    @Test
    void shouldExceptionHeightTooLarge() {
        assertThrows(
                GameException.class,
                () -> service.createNewGame(10, 31, 10)
        );
    }
}