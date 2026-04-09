package cz.tul.stin.gameapi.model;


import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ExternalGameTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldPopulateAllFields_whenUsingSetters() {
        // Given
        ExternalGame externalGame = new ExternalGame();

        // When
        externalGame.setTitle("Hades");
        externalGame.setGenre("Rogue-like");
        externalGame.setPlatform("PC");

        // Then
        assertEquals("Hades", externalGame.getTitle());
        assertEquals("Rogue-like", externalGame.getGenre());
        assertEquals("PC", externalGame.getPlatform());
    }

    @Test
    void shouldIgnoreUnknownJsonProperties_whenDeserializing() throws Exception {
        // Given
        String json = "{" +
                "\"title\":\"Hades\"," +
                "\"genre\":\"Rogue-like\"," +
                "\"platform\":\"PC\"," +
                "\"unknownField\":\"ignored\"" +
                "}";

        // When
        ExternalGame externalGame = objectMapper.readValue(json, ExternalGame.class);

        // Then
        assertEquals("Hades", externalGame.getTitle());
        assertEquals("Rogue-like", externalGame.getGenre());
        assertEquals("PC", externalGame.getPlatform());
    }

    @Test
    void shouldAllowNullValues_whenUsingDefaultConstructor() {
        // Given

        // When
        ExternalGame externalGame = new ExternalGame();

        // Then
        assertNull(externalGame.getTitle());
        assertNull(externalGame.getGenre());
        assertNull(externalGame.getPlatform());
    }
}