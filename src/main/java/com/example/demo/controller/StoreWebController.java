package com.example.demo.controller;

import com.example.demo.exception.BusinessRuleException;
import com.example.demo.model.Game;
import com.example.demo.model.User;
import com.example.demo.service.GameService;
import com.example.demo.service.StoreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StoreWebController {

    private final GameService gameService;
    private final StoreService storeService;

    public StoreWebController(GameService gameService, StoreService storeService) {
        this.gameService = gameService;
        this.storeService = storeService;
    }

    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/store";
    }

    @GetMapping("/store")
    public String showStore(
            @RequestParam(defaultValue = "1") int userId,
            @RequestParam(defaultValue = "ALL") String platform,
            @RequestParam(required = false) String search,
            Model model) {

        User currentUser = storeService.getUserById(userId);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", storeService.getAllUsers());
        model.addAttribute("games", gameService.getStoreGames(platform, search));
        model.addAttribute("libraryGames", storeService.getUserLibrary(userId));
        model.addAttribute("selectedPlatform", platform);
        model.addAttribute("search", search != null ? search : "");
        return "store";
    }

    @GetMapping("/store/game/{id}")
    public String showGameDetails(
            @PathVariable int id,
            @RequestParam(defaultValue = "1") int userId,
            Model model) {

        User currentUser = storeService.getUserById(userId);
        Game game = gameService.getGameById(id);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", storeService.getAllUsers());
        model.addAttribute("game", game);
        model.addAttribute("isOwned", storeService.isGameOwned(userId, id));
        model.addAttribute("reviews", storeService.getReviewsForGame(id));
        return "game-details";
    }

    @PostMapping("/store/buy/{gameId}")
    public String purchaseGame(
            @PathVariable int gameId,
            @RequestParam(defaultValue = "1") int userId,
            RedirectAttributes redirectAttributes) {
        try {
            storeService.purchaseGame(userId, gameId);
            redirectAttributes.addFlashAttribute("successMessage", "Покупка успешно завершена! Игра добавлена в вашу библиотеку.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/store/game/" + gameId + "?userId=" + userId;
    }

    @PostMapping("/store/wallet/topup")
    public String topUpWallet(
            @RequestParam int userId,
            @RequestParam double amount,
            RedirectAttributes redirectAttributes) {
        try {
            storeService.topUpBalance(userId, amount);
            redirectAttributes.addFlashAttribute("successMessage", "Баланс успешно пополнен на $" + amount);
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/store?userId=" + userId;
    }

    @GetMapping("/store/library")
    public String showLibrary(
            @RequestParam(defaultValue = "1") int userId,
            Model model) {

        model.addAttribute("currentUser", storeService.getUserById(userId));
        model.addAttribute("users", storeService.getAllUsers());
        model.addAttribute("libraryGames", storeService.getUserLibrary(userId));
        return "library";
    }@PostMapping("/store/game/{gameId}/review")
    public String addReview(
            @PathVariable int gameId,
            @RequestParam int userId,
            @RequestParam int score,
            @RequestParam String comment,
            RedirectAttributes redirectAttributes) {
        try {
            storeService.addReview(userId, gameId, score, comment);
            redirectAttributes.addFlashAttribute("successMessage", "Отзыв опубликован! Рейтинг игры обновлён.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/store/game/" + gameId + "?userId=" + userId;
    }
}