package ru.egus.minesweeper.service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import ru.egus.minesweeper.exception.GameException;
import ru.egus.minesweeper.model.Game;
import ru.egus.minesweeper.dto.GameInfoResponse;

@Service
public class MinesweeperService {

    private final Map<UUID, Game> games = new ConcurrentHashMap<>();

    public GameInfoResponse createNewGame(int width, int height, int minesCount) {
        validateGameParameters(width, height, minesCount);

        Game game = new Game(width, height, minesCount);
        games.put(game.getGameId(), game);

        return game.toResponse();
    }

    public GameInfoResponse makeMove(UUID gameId, int row, int col) {
        Game game = games.get(gameId);

        if (game == null) {
            throw new GameException("игра не найдена");
        }

        return game.makeMove(row, col);
    }

    private void validateGameParameters(int width, int height, int minesCount) {
        if (width < 1 || width > 30) {
            throw new GameException("ширина должна быть от 1 до 30");
        }

        if (height < 1 || height > 30) {
            throw new GameException("высота должна быть от 1 до 30");
        }

        int maxMines = width * height - 1;
        if (minesCount < 1 || minesCount > maxMines) {
            throw new GameException("количество мин должно быть меньше количества ячеек");
        }
    }
}
