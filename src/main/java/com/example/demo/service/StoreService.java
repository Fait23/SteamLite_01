package com.example.demo.service;

import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Game;
import com.example.demo.model.Publisher;
import com.example.demo.model.Review;
import com.example.demo.model.User;
import com.example.demo.model.WalletTopUpForm;
import com.example.demo.model.WalletTransaction;
import com.example.demo.model.TransactionHistoryEntry;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.StoreRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class StoreService {

    private final StoreRepository storeRepository;
    private final GameRepository gameRepository;

    public StoreService(StoreRepository storeRepository, GameRepository gameRepository) {
        this.storeRepository = storeRepository;
        this.gameRepository = gameRepository;
    }

    public List<Publisher> getAllPublishers() {
        return storeRepository.findAllPublishers();
    }

    public void addPublisher(Publisher publisher) {
        if (publisher.getName() == null || publisher.getName().isBlank()) {
            throw new BusinessRuleException("Название издателя обязательно");
        }
        if (publisher.getCountry() == null || publisher.getCountry().isBlank()) {
            throw new BusinessRuleException("Страна издателя обязательна");
        }
        try {
            storeRepository.savePublisher(publisher);
        } catch (DuplicateKeyException e) {
            throw new BusinessRuleException("Издатель с таким названием уже существует");
        }
    }


    public User getUserById(int userId) {
        return storeRepository.findUserById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь с ID " + userId + " не найден"));
    }

    @Transactional
    public void topUpWallet(int userId, WalletTopUpForm form) {
        BigDecimal amount = form.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ONE) < 0 || amount.compareTo(new BigDecimal("500.00")) > 0
                || amount.stripTrailingZeros().scale() > 2) {
            throw new BusinessRuleException("Сумма пополнения должна быть от $1 до $500");
        }
        String method = form.getPaymentMethod();
        BigDecimal bonus = BigDecimal.ZERO;
        String cardLastFour = null;
        String promoCode = null;
        if ("CARD".equals(method)) {
            if (form.getCardLastFour() == null || !form.getCardLastFour().matches("[0-9]{4}")) {
                throw new BusinessRuleException("Для тестовой оплаты укажите последние 4 цифры карты");
            }
            cardLastFour = form.getCardLastFour();
        } else if ("PROMO".equals(method)) {
            promoCode = form.getPromoCode() == null ? "" : form.getPromoCode().trim().toUpperCase(Locale.ROOT);
            if (!"WELCOME20".equals(promoCode)) {
                throw new BusinessRuleException("Промокод не распознан");
            }
            if (storeRepository.hasRedeemedPromo(userId, promoCode)) {
                throw new BusinessRuleException("Промокод WELCOME20 уже использован для этого аккаунта");
            }
            bonus = new BigDecimal("20.00");
        } else {
            throw new BusinessRuleException("Выберите доступный способ пополнения");
        }

        getUserById(userId);
        storeRepository.creditWalletBalance(userId, amount.add(bonus));
        try {
            storeRepository.saveWalletTransaction(userId, amount, bonus, method, cardLastFour, promoCode);
        } catch (DuplicateKeyException exception) {
            throw new BusinessRuleException("Промокод уже использован для этого аккаунта");
        }
    }
    @Transactional
    public void purchaseGame(int userId, int gameId) {
        User user = getUserById(userId);
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new ResourceNotFoundException("Игра не найдена"));

        if (!"APPROVED".equalsIgnoreCase(game.getStatus())) {
            throw new BusinessRuleException("Игра ещё не прошла модерацию и недоступна для покупки");
        }
        if (storeRepository.isGameOwned(userId, gameId)) {
            throw new BusinessRuleException("Игра «" + game.getTitle() + "» уже есть в вашей библиотеке");
        }
        double finalPrice = game.getFinalPrice();
        BigDecimal purchasePrice = BigDecimal.valueOf(finalPrice);
        if (BigDecimal.valueOf(user.getBalance()).compareTo(purchasePrice) < 0) {
            throw new BusinessRuleException("Недостаточно средств на балансе");
        }

        if (!storeRepository.debitUserBalance(userId, purchasePrice)) {
            throw new BusinessRuleException("Недостаточно средств на балансе");
        }
        try {
            storeRepository.addToLibrary(userId, gameId, finalPrice);
            storeRepository.recordGamePurchase(userId, gameId, game.getTitle(), purchasePrice);
        } catch (DuplicateKeyException exception) {
            throw new BusinessRuleException("Игра «" + game.getTitle() + "» уже есть в вашей библиотеке");
        }
        storeRepository.removeFromWishlist(userId, gameId);
    }

    public boolean isInWishlist(int userId, int gameId) {
        return storeRepository.isInWishlist(userId, gameId);
    }

    public void toggleWishlist(int userId, int gameId) {
        if (storeRepository.isGameOwned(userId, gameId)) {
            throw new BusinessRuleException("Эта игра уже куплена и находится в вашей библиотеке");
        }
        storeRepository.toggleWishlist(userId, gameId);
    }

    public List<Game> getUserWishlist(int userId) {
        return storeRepository.findWishlistGames(userId);
    }
    public boolean isGameOwned(int userId, int gameId) {
        return storeRepository.isGameOwned(userId, gameId);
    }

    public List<Game> getUserLibrary(int userId) {
        return storeRepository.findLibraryGames(userId);
    }

    public List<Review> getReviewsForGame(int gameId) {
        return storeRepository.findReviewsByGameId(gameId);
    }

    public double getAverageReviewRating(int gameId) {
        Double averageScore = storeRepository.calculateAverageScore(gameId);
        return averageScore == null ? 0.0 : averageScore / 2.0;
    }

    public List<WalletTransaction> getWalletTransactions(int userId) {
        return storeRepository.findWalletTransactions(userId);
    }

    public List<TransactionHistoryEntry> getTransactionHistory(int userId) {
        return storeRepository.findTransactionHistory(userId);
    }

    @Transactional
    public void addReview(int userId, int gameId, int score, String comment) {
        if (score < 1 || score > 5) {
            throw new BusinessRuleException("Оценка должна быть от 1 до 5 звёзд");
        }
        if (comment == null || comment.isBlank() || comment.length() > 500) {
            throw new BusinessRuleException("Отзыв должен содержать от 1 до 500 символов");
        }

        Review review = new Review();
        review.setUserId(userId);
        review.setGameId(gameId);
        review.setScore(score * 2);
        review.setComment(comment != null ? comment.trim() : "");

        try {
            storeRepository.saveReview(review);
        } catch (DuplicateKeyException e) {
            throw new BusinessRuleException("Вы уже оставили отзыв на эту игру");
        }

        Double avg = storeRepository.calculateAverageScore(gameId);
        if (avg != null) {
            gameRepository.updateRating(gameId, avg);
        }
    }

    @Transactional
    public boolean deleteReview(int reviewId, int gameId, int userId, boolean admin) {
        if (!storeRepository.deleteReview(reviewId, gameId, userId, admin)) {
            return false;
        }
        Double averageScore = storeRepository.calculateAverageScore(gameId);
        gameRepository.updateRating(gameId, averageScore == null ? 0.0 : averageScore);
        return true;
    }

    public double getTotalRevenue() {
        return storeRepository.calculateTotalStoreRevenue();
    }

    public int getTotalSalesCount() {
        return storeRepository.countTotalPurchases();
    }
}