package ru.egus.minesweeper.dto;

import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GameInfoResponse {

    private UUID game_id;
    private Integer width;
    private Integer height;
    private Integer mines_count;
    private List<List<String>> field;
    private Boolean completed;
}