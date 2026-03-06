package ru.egus.minesweeper.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.egus.minesweeper.dto.GameInfoResponse;
import ru.egus.minesweeper.dto.GameTurnRequest;
import ru.egus.minesweeper.dto.NewGameRequest;
import ru.egus.minesweeper.service.MinesweeperService;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "https://minesweeper-test.studiotg.ru")
@RequiredArgsConstructor
@Validated
public class MinesweeperController {

    private final MinesweeperService minesweeperService;

    @PostMapping("/new")
    public ResponseEntity<GameInfoResponse> newGame(
            @Valid @RequestBody NewGameRequest request) {

        GameInfoResponse response = minesweeperService.createNewGame(
                request.getWidth(),
                request.getHeight(),
                request.getMines_count()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/turn")
    public ResponseEntity<GameInfoResponse> makeTurn(
            @Valid @RequestBody GameTurnRequest request) {

        GameInfoResponse response = minesweeperService.makeMove(
                request.getGame_id(),
                request.getRow(),
                request.getCol()
        );

        return ResponseEntity.ok(response);
    }
}
