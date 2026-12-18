package com.example.demo.service;

import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Game;
import com.example.demo.repository.GameRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameService {

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }

    public List<Game> getStoreGames(String platform, String search, String genre, boolean freeOnly,
                                    boolean discountedOnly, String sort, int limit, int offset) {
        return gameRepository.findApprovedByFilter(platform, search, genre, freeOnly, discountedOnly,
                sort, limit, offset);
    }

    public int countStoreGames(String platform, String search, String genre, boolean freeOnly,
                               boolean discountedOnly) {
        return gameRepository.countApprovedByFilter(platform, search, genre, freeOnly, discountedOnly);
    }

    public List<String> getStoreGenres() {
        return gameRepository.findApprovedGenres();
    }

    public List<Game> getTopDiscountedGames(int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return gameRepository.findTopDiscountedApproved(limit);
    }

    public List<Game> getSimilarGames(String genre, int excludedGameId, int limit) {
        if (genre == null || genre.isBlank() || limit <= 0) {
            return List.of();
        }
        return gameRepository.findSimilarApprovedByGenre(genre.trim(), excludedGameId, limit);
    }

    public Game getGameById(int id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Игра с ID " + id + " не найдена"));
    }

    public void addGame(Game game) {
        validateGame(game);
        if (game.getStatus() == null || game.getStatus().isBlank()) {
            game.setStatus("PENDING");
        }
        gameRepository.save(game);
    }

    public void updateGame(int id, Game game) {
        validateGame(game);
        if (!gameRepository.update(id, game)) {
            throw new ResourceNotFoundException("Невозможно обновить: игра с ID " + id + " не найдена");
        }
    }

    public void deleteGame(int id) {
        if (!gameRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Невозможно удалить: игра с ID " + id + " не найдена");
        }
    }

    public void toggleApprovalStatus(int id) {
        Game game = getGameById(id);
        String nextStatus = "APPROVED".equalsIgnoreCase(game.getStatus()) ? "PENDING" : "APPROVED";
        game.setStatus(nextStatus);
        gameRepository.update(id, game);
    }

    private void validateGame(Game game) {
        if (game.getTitle() == null || game.getTitle().isBlank()) {
            throw new BusinessRuleException("Название игры не может быть пустым");
        }
        if (game.getPlatform() == null || game.getPlatform().isBlank()) {
            throw new BusinessRuleException("Платформа должна быть указана (PC, CONSOLE или MOBILE)");
        }
        if (game.getPublisherId() <= 0) {
            throw new BusinessRuleException("Выберите издателя игры");
        }
        if (game.getPrice() < 0) {
            throw new BusinessRuleException("Цена игры не может быть отрицательной");
        }
        if (game.getRating() < 0 || game.getRating() > 10) {
            throw new BusinessRuleException("Рейтинг должен быть в диапазоне от 0 до 10");
        }
    }
}