package com.example.demo.controller;

import com.example.demo.model.Game;
import com.example.demo.service.GameService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<List<Game>> getAllGames() {
        return ResponseEntity.ok(gameService.getAllGames());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Game> getGameById(@PathVariable int id) {
        return ResponseEntity.ok(gameService.getGameById(id));
    }

    @PostMapping
    public ResponseEntity<String> createGame(@Valid @RequestBody Game game) {
        gameService.addGame(game);
        return ResponseEntity.status(HttpStatus.CREATED).body("Игра успешно добавлена");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateGame(@PathVariable int id, @Valid @RequestBody Game game) {
        gameService.updateGame(id, game);
        return ResponseEntity.ok("Игра обновлена");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteGame(@PathVariable int id) {
        gameService.deleteGame(id);
        return ResponseEntity.ok("Игра удалена");
    }
}