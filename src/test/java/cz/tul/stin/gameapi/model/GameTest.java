package cz.tul.stin.gameapi.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class GameTest {

    @Test
    void shouldPopulateAllFields_whenUsingAllArgsConstructor() {
        // Given

        // When
        Game game = new Game(7L, "Hades", "Rogue-like", "PC");

        // Then
        assertEquals(7L, game.getId());
        assertEquals("Hades", game.getTitle());
        assertEquals("Rogue-like", game.getGenre());
        assertEquals("PC", game.getPlatform());
    }

    @Test
    void shouldAllowMutatingFields_whenUsingSetters() {
        // Given
        Game game = new Game();

        // When
        game.setId(8L);
        game.setTitle("Celeste");
        game.setGenre("Platformer");
        game.setPlatform("PC/Switch");

        // Then
        assertEquals(8L, game.getId());
        assertEquals("Celeste", game.getTitle());
        assertEquals("Platformer", game.getGenre());
        assertEquals("PC/Switch", game.getPlatform());
    }

    @Test
    void shouldImplementEqualityAndToStringConsistently() {
        // Given
        Game first = new Game(1L, "Hades", "Rogue-like", "PC");
        Game second = new Game(1L, "Hades", "Rogue-like", "PC");

        // When / Then
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotNull(first.toString());
    }

    @Test
    void shouldAllowNullValues_whenUsingNoArgsConstructor() {
        // Given

        // When
        Game game = new Game();

        // Then
        assertNull(game.getId());
        assertNull(game.getTitle());
        assertNull(game.getGenre());
        assertNull(game.getPlatform());
    }
}