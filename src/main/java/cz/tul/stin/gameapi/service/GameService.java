package cz.tul.stin.gameapi.service;

import cz.tul.stin.gameapi.model.ExternalGame;
import cz.tul.stin.gameapi.model.Game;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class GameService {

    private final List<Game> games = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final RestTemplate restTemplate;

    public GameService() {
        this(new RestTemplate());
    }

    public GameService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        games.add(new Game(idGenerator.getAndIncrement(), "The Witcher 3", "RPG", "PC"));
        games.add(new Game(idGenerator.getAndIncrement(), "Doom Eternal", "Shooter", "PC/Console"));
    }

    public List<Game> getAllGames(String genreFilter) {
        if (genreFilter != null && !genreFilter.isEmpty()) {
            return games.stream()
                .filter(g -> g.getGenre().equalsIgnoreCase(genreFilter))
                .collect(Collectors.toList());
        }
        return games;
    }

    public Optional<Game> getGameById(Long id) {
        return games.stream()
            .filter(game -> game.getId().equals(id))
            .findFirst();
    }

    public Game addGame(Game game) {
        game.setId(idGenerator.getAndIncrement());
        games.add(game);
        return game;
    }

    public boolean deleteGame(Long id) {
        return games.removeIf(game -> game.getId().equals(id));
    }

    public ExternalGame[] fetchExternalGames() {
        String url = "https://www.freetogame.com/api/games?sort-by=popularity";
        ExternalGame[] response = restTemplate.getForObject(url, ExternalGame[].class);

        if (response != null && response.length > 5) {
            ExternalGame[] limitedResponse = new ExternalGame[5];
            System.arraycopy(response, 0, limitedResponse, 0, 5);
            return limitedResponse;
        }
        return response;
    }

    public Game saveExternalGameLocally(int externalId) {
        String url = "https://www.freetogame.com/api/game?id=" + externalId;
        ExternalGame externalDto = restTemplate.getForObject(url, ExternalGame.class);

        if (externalDto != null && externalDto.getTitle() != null) {
            Game newGame = new Game(
                idGenerator.getAndIncrement(),
                externalDto.getTitle(),
                externalDto.getGenre(),
                externalDto.getPlatform()
            );
            games.add(newGame);
            return newGame;
        }
        throw new RuntimeException("Hra nebyla v externím API nalezena.");
    }
}
