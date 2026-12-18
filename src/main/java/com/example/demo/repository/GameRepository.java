package com.example.demo.repository;

import com.example.demo.model.Game;
import java.util.List;
import java.util.Optional;

public interface GameRepository {
    List<Game> findAll();
    List<Game> findApprovedByFilter(String platform, String search, String genre, boolean freeOnly,
                                    boolean discountedOnly, String sort, int limit, int offset);
    int countApprovedByFilter(String platform, String search, String genre, boolean freeOnly,
                              boolean discountedOnly);
    List<String> findApprovedGenres();
    List<Game> findTopDiscountedApproved(int limit);
    List<Game> findSimilarApprovedByGenre(String genre, int excludedGameId, int limit);
    Optional<Game> findById(int id);
    void save(Game game);
    boolean update(int id, Game game);
    boolean deleteById(int id);
    void updateRating(int gameId, double newRating);
}