package ru.egus.minesweeper.model;

import java.util.*;

import lombok.Getter;
import ru.egus.minesweeper.dto.GameInfoResponse;
import ru.egus.minesweeper.exception.GameException;

@Getter
public class Game {

    private final UUID gameId;
    private final int width;
    private final int height;
    private final int minesCount;
    private final String[][] field;
    private final boolean[][] mines;
    private final boolean[][] revealed;
    private boolean completed;
    private boolean lost;

    public Game(int width, int height, int minesCount) {
        this.gameId = UUID.randomUUID();
        this.width = width;
        this.height = height;
        this.minesCount = minesCount;
        this.field = new String[height][width];
        this.mines = new boolean[height][width];
        this.revealed = new boolean[height][width];
        this.completed = false;
        this.lost = false;

        initializeField();
        placeMines();
    }

    private void initializeField() {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                field[i][j] = " ";
            }
        }
    }

    private void placeMines() {
        Random random = new Random();
        int minesPlaced = 0;

        while (minesPlaced < minesCount) {
            int row = random.nextInt(height);
            int col = random.nextInt(width);

            if (!mines[row][col]) {
                mines[row][col] = true;
                minesPlaced++;
            }
        }
    }

    public synchronized GameInfoResponse makeMove(int row, int col) {
        if (completed) {
            throw new GameException("игра уже завершена");
        }

        if (row < 0 || row >= height || col < 0 || col >= width) {
            throw new GameException("некорректные координаты ячейки");
        }

        if (revealed[row][col]) {
            throw new GameException("нельзя открыть уже открытую ячейку");
        }

        if (mines[row][col]) {
            lost = true;
            completed = true;
            revealAllMines();
        } else {
            revealCell(row, col);
            checkWin();
        }

        return toResponse();
    }

    private void revealCell(int row, int col) {
        if (row < 0 || row >= height || col < 0 || col >= width) {
            return;
        }

        if (revealed[row][col] || mines[row][col]) {
            return;
        }

        revealed[row][col] = true;
        int adjacentMines = countAdjacentMines(row, col);
        field[row][col] = String.valueOf(adjacentMines);

        if (adjacentMines == 0) {
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    if (dr != 0 || dc != 0) {
                        revealCell(row + dr, col + dc);
                    }
                }
            }
        }
    }

    private int countAdjacentMines(int row, int col) {
        int count = 0;

        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;

                int r = row + dr;
                int c = col + dc;

                if (r >= 0 && r < height && c >= 0 && c < width && mines[r][c]) {
                    count++;
                }
            }
        }

        return count;
    }

    private void revealAllMines() {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (mines[i][j]) {
                    field[i][j] = "X";
                }
            }
        }
    }

    private void checkWin() {
        int revealedCount = 0;

        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (revealed[i][j]) {
                    revealedCount++;
                }
            }
        }

        if (revealedCount == (width * height - minesCount)) {
            completed = true;
            revealMinesOnWin();
        }
    }

    private void revealMinesOnWin() {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if (mines[i][j]) {
                    field[i][j] = "M";
                }
            }
        }
    }

    public GameInfoResponse toResponse() {
        List<List<String>> fieldList = new ArrayList<>();

        for (int i = 0; i < height; i++) {
            List<String> row = new ArrayList<>();
            for (int j = 0; j < width; j++) {
                row.add(field[i][j]);
            }
            fieldList.add(row);
        }

        return new GameInfoResponse(
                gameId,
                width,
                height,
                minesCount,
                fieldList,
                completed
        );
    }
}
