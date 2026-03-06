package ru.egus.minesweeper.dto;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GameTurnRequest {

    @NotNull
    private UUID game_id;

    @NotNull
    @Min(0)
    private Integer row;

    @NotNull
    @Min(0)
    private Integer col;
}
