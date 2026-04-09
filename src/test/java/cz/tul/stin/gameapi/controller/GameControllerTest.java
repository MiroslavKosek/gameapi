package cz.tul.stin.gameapi.controller;

import cz.tul.stin.gameapi.model.ExternalGame;
import cz.tul.stin.gameapi.model.Game;
import cz.tul.stin.gameapi.service.GameService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameControllerTest {

    @Mock
    private GameService gameService;

    @InjectMocks
    private GameController gameController;

    private Game sampleGame;
    private ExternalGame[] externalGames;

    @BeforeEach
    void setUp() {
        sampleGame = new Game(10L, "Hades", "Rogue-like", "PC");

        ExternalGame externalGame = new ExternalGame();
        externalGame.setTitle("Hades");
        externalGame.setGenre("Rogue-like");
        externalGame.setPlatform("PC");
        externalGames = new ExternalGame[] { externalGame };
    }

    @Test
    void shouldReturnGamesFromService_whenGettingAllGamesWithoutGenreFilter() {
        // Given
        when(gameService.getAllGames(null)).thenReturn(List.of(sampleGame));

        // When
        List<Game> result = gameController.getAllGames(null);

        // Then
        assertEquals(1, result.size());
        assertEquals("Hades", result.get(0).getTitle());
    }

    @Test
    void shouldReturnOkResponseWithGame_whenGameExistsById() {
        // Given
        when(gameService.getGameById(10L)).thenReturn(Optional.of(sampleGame));

        // When
        ResponseEntity<Game> response = gameController.getGameById(10L);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(sampleGame, response.getBody());
    }

    @Test
    void shouldReturnNotFoundResponse_whenGameDoesNotExistById() {
        // Given
        when(gameService.getGameById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<Game> response = gameController.getGameById(999L);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void shouldReturnBadRequest_whenGameTitleIsNull() {
        // Given
        Game invalidGame = new Game(null, null, "Action", "PC");

        // When
        ResponseEntity<Game> response = gameController.addGame(invalidGame);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void shouldReturnBadRequest_whenGameTitleIsEmpty() {
        // Given
        Game invalidGame = new Game(null, "", "Action", "PC");

        // When
        ResponseEntity<Game> response = gameController.addGame(invalidGame);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void shouldReturnOkResponseWithSavedGame_whenGameIsValid() {
        // Given
        Game validGame = new Game(null, "Hades", "Rogue-like", "PC");
        when(gameService.addGame(validGame)).thenReturn(sampleGame);

        // When
        ResponseEntity<Game> response = gameController.addGame(validGame);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(sampleGame, response.getBody());
    }

    @Test
    void shouldReturnNoContent_whenDeleteGameSucceeds() {
        // Given
        when(gameService.deleteGame(10L)).thenReturn(true);

        // When
        ResponseEntity<Void> response = gameController.deleteGame(10L);

        // Then
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertFalse(response.hasBody());
    }

    @Test
    void shouldReturnNotFound_whenDeleteGameFails() {
        // Given
        when(gameService.deleteGame(999L)).thenReturn(false);

        // When
        ResponseEntity<Void> response = gameController.deleteGame(999L);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.hasBody());
    }

    @Test
    void shouldReturnExternalGames_whenFetchingExternalGames() {
        // Given
        when(gameService.fetchExternalGames()).thenReturn(externalGames);

        // When
        ExternalGame[] result = gameController.getExternalGames();

        // Then
        assertEquals(1, result.length);
        assertEquals("Hades", result[0].getTitle());
    }

    @Test
    void shouldReturnOkResponse_whenImportingExternalGameSucceeds() {
        // Given
        when(gameService.saveExternalGameLocally(452)).thenReturn(sampleGame);

        // When
        ResponseEntity<Game> response = gameController.importExternalGame(452);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(sampleGame, response.getBody());
    }

    @Test
    void shouldReturnBadRequest_whenImportingExternalGameThrowsException() {
        // Given
        doThrow(new RuntimeException("boom")).when(gameService).saveExternalGameLocally(eq(452));

        // When
        ResponseEntity<Game> response = gameController.importExternalGame(452);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void shouldUseDefaultExternalId_whenImportingExternalGameWithoutParameter() {
        // Given
        when(gameService.saveExternalGameLocally(452)).thenReturn(sampleGame);

        // When
        ResponseEntity<Game> response = gameController.importExternalGame(452);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(sampleGame, response.getBody());
    }
}