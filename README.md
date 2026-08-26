# Game API

A Spring Boot REST API for a game catalogue, with filtering by genre and an import path
for games coming from an external source.

## Endpoints

| Method | Path | What it does |
|---|---|---|
| `GET` | `/api/games` | All games. `?genre=` filters by genre. |
| `GET` | `/api/games/{id}` | One game, or 404. |
| `POST` | `/api/games` | Adds a game. Rejects an empty title with 400. |

`requests.http` in the repository root has ready-made calls for each endpoint, runnable
straight from IntelliJ or the VS Code REST Client.

## Design notes

**Two models, on purpose.** `Game` is the shape this API owns and returns. `ExternalGame`
is the shape the upstream source sends. Mapping between them lives in `GameService`, so
a change in the external payload touches one class and cannot leak into the controller
or into what clients already depend on.

**The controller has no logic.** It validates the request and delegates. That is what
lets `GameServiceTest` cover the actual behaviour without a running web layer, while
`GameControllerTest` only has to prove the wiring and the status codes.

## Layout

```text
src/main/java/cz/tul/stin/gameapi/
  GameApiApplication.java
  controller/GameController.java
  service/GameService.java
  model/Game.java, ExternalGame.java
src/test/java/cz/tul/stin/gameapi/     # one test class per unit
```

## Running it

```shell
./mvnw spring-boot:run           # http://localhost:8080
```

On Windows use `mvnw.cmd`. No local Maven install needed, the wrapper fetches it.

## Tests

```shell
./mvnw test
```

JUnit with Mockito. Controller, service and both models are covered separately.

## Stack

Java, Spring Boot (Web MVC), Lombok, Jackson, JUnit, Mockito, Maven.

## Licence

MIT, see [LICENSE](./LICENSE).
