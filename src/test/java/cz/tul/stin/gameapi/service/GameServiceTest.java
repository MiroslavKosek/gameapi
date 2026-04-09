package cz.tul.stin.gameapi.service;

import cz.tul.stin.gameapi.model.ExternalGame;
import cz.tul.stin.gameapi.model.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private GameService gameService;

    private ExternalGame externalGame;
    private ExternalGame secondExternalGame;

    @BeforeEach
    void setUp() {
        externalGame = new ExternalGame();
        externalGame.setTitle("Hades");
        externalGame.setGenre("Rogue-like");
        externalGame.setPlatform("PC");

        secondExternalGame = new ExternalGame();
        secondExternalGame.setTitle("Celeste");
        secondExternalGame.setGenre("Platformer");
        secondExternalGame.setPlatform("PC/Switch");
    }

    @Test
    void shouldReturnAllGames_whenGenreFilterIsNull() {
        // Given

        // When
        List<Game> result = gameService.getAllGames(null);

        // Then
        assertEquals(2, result.size());
        assertEquals("The Witcher 3", result.get(0).getTitle());
        assertEquals("Doom Eternal", result.get(1).getTitle());
    }

    @Test
    void shouldReturnAllGames_whenGenreFilterIsEmpty() {
        // Given

        // When
        List<Game> result = gameService.getAllGames("");

        // Then
        assertEquals(2, result.size());
    }

    @Test
    void shouldReturnOnlyMatchingGames_whenGenreFilterMatchesExistingGenre() {
        // Given

        // When
        List<Game> result = gameService.getAllGames("rpg");

        // Then
        assertEquals(1, result.size());
        assertEquals("The Witcher 3", result.get(0).getTitle());
    }

    @Test
    void shouldReturnEmptyList_whenGenreFilterDoesNotMatchAnyGame() {
        // Given

        // When
        List<Game> result = gameService.getAllGames("Strategy");

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnGame_whenGameExistsById() {
        // Given

        // When
        var result = gameService.getGameById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("The Witcher 3", result.get().getTitle());
    }

    @Test
    void shouldReturnEmptyOptional_whenGameDoesNotExistById() {
        // Given

        // When
        var result = gameService.getGameById(999L);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldAssignNewIdAndStoreGame_whenAddingGame() {
        // Given
        Game gameToAdd = new Game(null, "Bastion", "Action", "PC");

        // When
        Game result = gameService.addGame(gameToAdd);

        // Then
        assertEquals(3L, result.getId());
        assertEquals("Bastion", result.getTitle());
        assertEquals(result, gameService.getGameById(3L).orElseThrow());
    }

    @Test
    void shouldReturnTrue_whenDeletingExistingGame() {
        // Given

        // When
        boolean deleted = gameService.deleteGame(1L);

        // Then
        assertTrue(deleted);
        assertTrue(gameService.getGameById(1L).isEmpty());
    }

    @Test
    void shouldReturnFalse_whenDeletingNonExistingGame() {
        // Given

        // When
        boolean deleted = gameService.deleteGame(999L);

        // Then
        assertFalse(deleted);
    }

    @Test
    void shouldReturnExternalGamesUnchanged_whenResponseContainsFiveOrFewerItems() {
        // Given
        ExternalGame[] response = new ExternalGame[] { externalGame, secondExternalGame };
        when(restTemplate.getForObject(eq("https://www.freetogame.com/api/games?sort-by=popularity"), eq(ExternalGame[].class)))
                .thenReturn(response);

        // When
        ExternalGame[] result = gameService.fetchExternalGames();

        // Then
        assertEquals(2, result.length);
        assertEquals("Hades", result[0].getTitle());
        assertEquals("Celeste", result[1].getTitle());
    }

    @Test
    void shouldLimitExternalGamesToFiveItems_whenResponseContainsMoreThanFiveItems() {
        // Given
        ExternalGame[] response = new ExternalGame[] {
            externalGame,
            secondExternalGame,
            createExternalGame("Game 3"),
            createExternalGame("Game 4"),
            createExternalGame("Game 5"),
            createExternalGame("Game 6")
        };
        when(restTemplate.getForObject(eq("https://www.freetogame.com/api/games?sort-by=popularity"), eq(ExternalGame[].class)))
                .thenReturn(response);

        // When
        ExternalGame[] result = gameService.fetchExternalGames();

        // Then
        assertEquals(5, result.length);
        assertEquals("Hades", result[0].getTitle());
        assertEquals("Game 5", result[4].getTitle());
    }

    @Test
    void shouldReturnNull_whenExternalApiReturnsNullForGameList() {
        // Given
        when(restTemplate.getForObject(eq("https://www.freetogame.com/api/games?sort-by=popularity"), eq(ExternalGame[].class)))
                .thenReturn(null);

        // When
        ExternalGame[] result = gameService.fetchExternalGames();

        // Then
        assertNull(result);
    }

    @Test
    void shouldSaveExternalGameLocally_whenExternalGameIsReturned() {
        // Given
        when(restTemplate.getForObject(eq("https://www.freetogame.com/api/game?id=452"), eq(ExternalGame.class)))
                .thenReturn(externalGame);

        // When
        Game result = gameService.saveExternalGameLocally(452);

        // Then
        assertEquals(3L, result.getId());
        assertEquals("Hades", result.getTitle());
        assertEquals("Rogue-like", result.getGenre());
        assertEquals("PC", result.getPlatform());
        assertEquals(result, gameService.getGameById(3L).orElseThrow());
    }

    @Test
    void shouldThrowRuntimeException_whenExternalApiReturnsNullGame() {
        // Given
        when(restTemplate.getForObject(eq("https://www.freetogame.com/api/game?id=999"), eq(ExternalGame.class)))
                .thenReturn(null);

        // When / Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> gameService.saveExternalGameLocally(999));
        assertEquals("Hra nebyla v externím API nalezena.", exception.getMessage());
    }

    @Test
    void shouldThrowRuntimeException_whenExternalGameHasNullTitle() {
        // Given
        ExternalGame invalidExternalGame = new ExternalGame();
        invalidExternalGame.setGenre("Adventure");
        invalidExternalGame.setPlatform("PC");
        when(restTemplate.getForObject(eq("https://www.freetogame.com/api/game?id=123"), eq(ExternalGame.class)))
                .thenReturn(invalidExternalGame);

        // When / Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> gameService.saveExternalGameLocally(123));
        assertEquals("Hra nebyla v externím API nalezena.", exception.getMessage());
    }

    private ExternalGame createExternalGame(String title) {
        ExternalGame game = new ExternalGame();
        game.setTitle(title);
        game.setGenre("Genre");
        game.setPlatform("PC");
        return game;
    }
}