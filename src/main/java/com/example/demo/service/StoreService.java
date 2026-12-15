package com.example.demo.service;

import com.example.demo.exception.BusinessRuleException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Game;
import com.example.demo.model.Publisher;
import com.example.demo.model.Review;
import com.example.demo.model.User;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.StoreRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    public List<User> getAllUsers() {
        return storeRepository.findAllUsers();
    }

    public User getUserById(int userId) {
        return storeRepository.findUserById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь с ID " + userId + " не найден"));
    }

    public void topUpBalance(int userId, double amount) {
        if (amount <= 0 || amount > 1000) {
            throw new BusinessRuleException("Сумма пополнения должна быть от $1 до $1000");
        }
        User user = getUserById(userId);
        double updated = Math.round((user.getBalance() + amount) * 100.0) / 100.0;
        storeRepository.updateUserBalance(userId, updated);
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
        if (user.getBalance() < game.getPrice()) {
            throw new BusinessRuleException("Недостаточно средств на балансе. Необходимо: $" + game.getPrice());
        }

        double remainingBalance = Math.round((user.getBalance() - game.getPrice()) * 100.0) / 100.0;
        storeRepository.updateUserBalance(userId, remainingBalance);
        storeRepository.addToLibrary(userId, gameId, game.getPrice());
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

    @Transactional
    public void addReview(int userId, int gameId, int score, String comment) {if (score < 1 || score > 10) {
        throw new BusinessRuleException("Оценка должна быть от 1 до 10");
    }
        if (!storeRepository.isGameOwned(userId, gameId)) {
            throw new BusinessRuleException("Оставлять отзывы могут только владельцы игры");
        }

        Review review = new Review();
        review.setUserId(userId);
        review.setGameId(gameId);
        review.setScore(score);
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

    public double getTotalRevenue() {
        return storeRepository.calculateTotalStoreRevenue();
    }

    public int getTotalSalesCount() {
        return storeRepository.countTotalPurchases();
    }
}