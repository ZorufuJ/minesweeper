package ru.egus.minesweeper.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NewGameRequest {

    @NotNull
    @Min(1)
    @Max(30)
    private Integer width;

    @NotNull
    @Min(1)
    @Max(30)
    private Integer height;

    @NotNull
    @Min(1)
    private Integer mines_count;
}
