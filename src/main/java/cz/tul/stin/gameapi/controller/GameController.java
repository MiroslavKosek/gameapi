package cz.tul.stin.gameapi.controller;

import cz.tul.stin.gameapi.model.ExternalGame;
import cz.tul.stin.gameapi.model.Game;
import cz.tul.stin.gameapi.service.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public List<Game> getAllGames(@RequestParam(required = false) String genre) {
        return gameService.getAllGames(genre);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Game> getGameById(@PathVariable Long id) {
        return gameService.getGameById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Game> addGame(@RequestBody Game game) {
        if (game.getTitle() == null || game.getTitle().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(gameService.addGame(game));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGame(@PathVariable Long id) {
        boolean removed = gameService.deleteGame(id);
        if (removed) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/external")
    public ExternalGame[] getExternalGames() {
        return gameService.fetchExternalGames();
    }

    @PostMapping("/external")
    public ResponseEntity<Game> importExternalGame(@RequestParam(defaultValue = "452") int externalId) {
        try {
            Game importedGame = gameService.saveExternalGameLocally(externalId);
            return ResponseEntity.ok(importedGame);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
