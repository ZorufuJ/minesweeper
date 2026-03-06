package ru.egus.minesweeper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.egus.minesweeper.dto.GameInfoResponse;
import ru.egus.minesweeper.dto.GameTurnRequest;
import ru.egus.minesweeper.dto.NewGameRequest;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//В целом, можно было замокать MinesweeperService, но в контексте данной задачи решил, что смысла в этом нет.
@SpringBootTest
@AutoConfigureMockMvc
public class MinesweeperControllerV1Test {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateNewGame() throws Exception {
        NewGameRequest request = new NewGameRequest();
        request.setWidth(10);
        request.setHeight(10);
        request.setMines_count(10);

        MvcResult result = mockMvc.perform(post("/api/v1/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.game_id").exists())
                .andExpect(jsonPath("$.width").value(10))
                .andExpect(jsonPath("$.height").value(10))
                .andExpect(jsonPath("$.mines_count").value(10))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.field").isArray())
                .andReturn();

        GameInfoResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                GameInfoResponse.class
        );

        assertThat(response.getGame_id()).isNotNull();
        assertThat(response.getField()).hasSize(10);
    }

    @Test
    void shouldMakeTurn() throws Exception {
        NewGameRequest newGameRequest = new NewGameRequest();
        newGameRequest.setWidth(10);
        newGameRequest.setHeight(10);
        newGameRequest.setMines_count(10);

        MvcResult createResult = mockMvc.perform(post("/api/v1/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newGameRequest)))
                .andExpect(status().isOk())
                .andReturn();

        GameInfoResponse gameResponse = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                GameInfoResponse.class
        );

        GameTurnRequest turnRequest = new GameTurnRequest();
        turnRequest.setGame_id(gameResponse.getGame_id());
        turnRequest.setRow(5);
        turnRequest.setCol(5);

        mockMvc.perform(post("/api/v1/turn")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turnRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.game_id").value(gameResponse.getGame_id().toString()))
                .andExpect(jsonPath("$.field").isArray());
    }

    @Test
    void shouldErrorMakeTurnAlreadyRevealed() throws Exception {
        NewGameRequest newGameRequest = new NewGameRequest();
        newGameRequest.setWidth(5);
        newGameRequest.setHeight(5);
        newGameRequest.setMines_count(3);

        MvcResult createResult = mockMvc.perform(post("/api/v1/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newGameRequest)))
                .andExpect(status().isOk())
                .andReturn();

        GameInfoResponse gameResponse = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                GameInfoResponse.class
        );

        GameTurnRequest turnRequest = new GameTurnRequest();
        turnRequest.setGame_id(gameResponse.getGame_id());
        turnRequest.setRow(2);
        turnRequest.setCol(2);

        mockMvc.perform(post("/api/v1/turn")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turnRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/turn")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turnRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void shouldErrorMakeTurnInvalidUuid() throws Exception {
        String invalidJson = """
                {
                    "gameId": "invalid-uuid",
                    "row": 5,
                    "col": 5
                }
                """;

        mockMvc.perform(post("/api/v1/turn")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }


    @Test
    void shouldErrorMakeTurnAfterGameCompleted() throws Exception {
        NewGameRequest newGameRequest = new NewGameRequest();
        newGameRequest.setWidth(3);
        newGameRequest.setHeight(3);
        newGameRequest.setMines_count(8);

        MvcResult createResult = mockMvc.perform(post("/api/v1/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newGameRequest)))
                .andExpect(status().isOk())
                .andReturn();

        GameInfoResponse gameResponse = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                GameInfoResponse.class
        );

        boolean completed = false;
        for (int i = 0; i < 3 && !completed; i++) {
            for (int j = 0; j < 3 && !completed; j++) {
                GameTurnRequest turnRequest = new GameTurnRequest();
                turnRequest.setGame_id(gameResponse.getGame_id());
                turnRequest.setRow(i);
                turnRequest.setCol(j);

                try {
                    MvcResult turnResult = mockMvc.perform(post("/api/v1/turn")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(turnRequest)))
                            .andReturn();

                    GameInfoResponse turnResponse = objectMapper.readValue(
                            turnResult.getResponse().getContentAsString(),
                            GameInfoResponse.class
                    );

                    if (turnResponse.getCompleted()) {
                        completed = true;
                        gameResponse = turnResponse;
                        break;
                    }
                } catch (Exception ignored) {
                }
            }
        }

        GameTurnRequest turnRequest = new GameTurnRequest();
        turnRequest.setGame_id(gameResponse.getGame_id());
        turnRequest.setRow(1);
        turnRequest.setCol(1);

        mockMvc.perform(post("/api/v1/turn")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turnRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("игра уже завершена"));
    }

    @Test
    void shouldErrorBadGameParameters() throws Exception {
        NewGameRequest request = new NewGameRequest();
        request.setWidth(1);
        request.setHeight(1);
        request.setMines_count(0);

        mockMvc.perform(post("/api/v1/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        request.setWidth(2);
        request.setHeight(1);
        request.setMines_count(1);

        mockMvc.perform(post("/api/v1/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}