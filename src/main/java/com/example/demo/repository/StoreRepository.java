package com.example.demo.repository;

import com.example.demo.model.Game;
import com.example.demo.model.Publisher;
import com.example.demo.model.Review;
import com.example.demo.model.User;
import com.example.demo.model.WalletTransaction;
import com.example.demo.model.TransactionHistoryEntry;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface StoreRepository {
    List<Publisher> findAllPublishers();
    void savePublisher(Publisher publisher);

    Optional<User> findUserById(int id);
    boolean debitUserBalance(int userId, BigDecimal amount);
    void creditWalletBalance(int userId, BigDecimal amount);
    boolean hasRedeemedPromo(int userId, String promoCode);
    void saveWalletTransaction(int userId, BigDecimal amount, BigDecimal bonus,
                               String paymentMethod, String cardLastFour, String promoCode);
    List<WalletTransaction> findWalletTransactions(int userId);
    List<TransactionHistoryEntry> findTransactionHistory(int userId);

    boolean isGameOwned(int userId, int gameId);
    void addToLibrary(int userId, int gameId, double purchasePrice);
    void recordGamePurchase(int userId, int gameId, String gameTitle, BigDecimal amount);
    List<Game> findLibraryGames(int userId);
    double calculateTotalStoreRevenue();
    int countTotalPurchases();

    boolean isInWishlist(int userId, int gameId);
    void toggleWishlist(int userId, int gameId);
    List<Game> findWishlistGames(int userId);
    void removeFromWishlist(int userId, int gameId);

    List<Review> findReviewsByGameId(int gameId);
    void saveReview(Review review);
    boolean deleteReview(int reviewId, int gameId, int userId, boolean admin);
    Double calculateAverageScore(int gameId);
}