package com.example.demo.repository;

import com.example.demo.model.Game;
import com.example.demo.model.Publisher;
import com.example.demo.model.Review;
import com.example.demo.model.User;

import java.util.List;
import java.util.Optional;

public interface StoreRepository {
    List<Publisher> findAllPublishers();
    void savePublisher(Publisher publisher);

    List<User> findAllUsers();
    Optional<User> findUserById(int id);
    void updateUserBalance(int userId, double newBalance);

    boolean isGameOwned(int userId, int gameId);
    void addToLibrary(int userId, int gameId, double purchasePrice);
    List<Game> findLibraryGames(int userId);
    double calculateTotalStoreRevenue();
    int countTotalPurchases();

    List<Review> findReviewsByGameId(int gameId);
    void saveReview(Review review);
    Double calculateAverageScore(int gameId);
}