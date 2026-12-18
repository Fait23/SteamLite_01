package com.example.demo.controller;

import com.example.demo.exception.BusinessRuleException;
import com.example.demo.model.AccountPrincipal;
import com.example.demo.model.Game;
import com.example.demo.model.ReviewForm;
import com.example.demo.model.WalletTopUpForm;
import com.example.demo.service.GameService;
import com.example.demo.service.StoreService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Controller
public class StoreWebController {

    private final GameService gameService;
    private final StoreService storeService;

    public StoreWebController(GameService gameService, StoreService storeService) {
        this.gameService = gameService;
        this.storeService = storeService;
    }

    private static final int CATALOG_PAGE_SIZE = 12;

    @GetMapping({"/", "/store"})
    public String showStore(
            @RequestParam(defaultValue = "ALL") String platform,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "") String genre,
            @RequestParam(defaultValue = "false") boolean free,
            @RequestParam(defaultValue = "false") boolean discounted,
            @RequestParam(defaultValue = "featured") String sort,
            @RequestParam(defaultValue = "0") int page,
            @AuthenticationPrincipal AccountPrincipal principal,
            Model model) {

        String selectedPlatform = normalizePlatform(platform);
        String selectedSort = normalizeSort(sort);
        String searchQuery = search == null ? "" : search.trim();
        String selectedGenre = genre == null ? "" : genre.trim();
        boolean freeOnly = free;
        boolean discountedOnly = discounted && !freeOnly;
        int totalGames = gameService.countStoreGames(selectedPlatform, searchQuery, selectedGenre,
                freeOnly, discountedOnly);
        int totalPages = Math.max(1, (totalGames + CATALOG_PAGE_SIZE - 1) / CATALOG_PAGE_SIZE);
        int currentPage = Math.max(0, Math.min(page, totalPages - 1));
        int userId = principal == null ? 0 : principal.getId();
        List<Game> libraryGames = principal == null ? List.of() : storeService.getUserLibrary(userId);
        model.addAttribute("games", gameService.getStoreGames(selectedPlatform, searchQuery, selectedGenre,
                freeOnly, discountedOnly, selectedSort, CATALOG_PAGE_SIZE, currentPage * CATALOG_PAGE_SIZE));
        model.addAttribute("featuredGames", gameService.getStoreGames(
                "ALL", "", "", false, false, "rating-desc", 5, 0));
        model.addAttribute("specialOffers", gameService.getTopDiscountedGames(4));
        model.addAttribute("libraryGames", libraryGames);
        model.addAttribute("ownedGameIds", libraryGames.stream().map(Game::getId).collect(Collectors.toSet()));
        model.addAttribute("wishlistGames", principal == null ? List.of() : storeService.getUserWishlist(userId));
        model.addAttribute("isAuthenticated", principal != null);
        model.addAttribute("selectedPlatform", selectedPlatform);
        model.addAttribute("search", searchQuery);
        model.addAttribute("selectedGenre", selectedGenre);
        model.addAttribute("freeOnly", freeOnly);
        model.addAttribute("discountedOnly", discountedOnly);
        model.addAttribute("selectedSort", selectedSort);
        model.addAttribute("page", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalGames", totalGames);
        model.addAttribute("pageNumbers", IntStream.range(0, totalPages).boxed().toList());
        model.addAttribute("genres", gameService.getStoreGenres());
        return "store";
    }

    private String normalizePlatform(String platform) {
        if (platform == null || platform.isBlank() || "ALL".equalsIgnoreCase(platform)) {
            return "ALL";
        }
        return switch (platform.trim().toUpperCase(Locale.ROOT)) {
            case "PC" -> "PC";
            case "CONSOLE" -> "CONSOLE";
            case "MOBILE" -> "MOBILE";
            default -> "ALL";
        };
    }

    private String normalizeSort(String sort) {
        if (sort == null) {
            return "featured";
        }
        return switch (sort) {
            case "price-asc", "price-desc", "rating-desc", "newest" -> sort;
            default -> "featured";
        };
    }

    @GetMapping("/store/game/{id}")
    public String showGameDetails(
            @PathVariable int id,
            @AuthenticationPrincipal AccountPrincipal principal,
            Model model) {

        int userId = principal == null ? 0 : principal.getId();
        Game game = gameService.getGameById(id);
        List<String> screenshots = Stream.of(game.getScreenshot1(), game.getScreenshot2())
                .filter(url -> url != null && !url.isBlank())
                .toList();
        var reviews = storeService.getReviewsForGame(id);

        model.addAttribute("game", game);
        model.addAttribute("screenshots", screenshots);
        model.addAttribute("similarGames", gameService.getSimilarGames(game.getCategory(), id, 4));
        model.addAttribute("isOwned", principal != null && storeService.isGameOwned(userId, id));
        model.addAttribute("isWishlisted", principal != null && storeService.isInWishlist(userId, id));
        model.addAttribute("libraryGames", principal == null ? List.of() : storeService.getUserLibrary(userId));
        model.addAttribute("wishlistGames", principal == null ? List.of() : storeService.getUserWishlist(userId));
        model.addAttribute("reviews", reviews);
        model.addAttribute("reviewCount", reviews.size());
        model.addAttribute("reviewAverage", storeService.getAverageReviewRating(id));
        model.addAttribute("reviewForm", new ReviewForm());
        model.addAttribute("isAuthenticated", principal != null);
        model.addAttribute("viewerId", userId);
        model.addAttribute("isAdmin", principal != null && principal.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())));
        return "game-details";
    }

    @PostMapping("/store/buy/{gameId}")
    public String purchaseGame(
            @PathVariable int gameId,
            @AuthenticationPrincipal AccountPrincipal principal,
            RedirectAttributes redirectAttributes) {
        int userId = principal.getId();
        try {
            storeService.purchaseGame(userId, gameId);
            redirectAttributes.addFlashAttribute("successMessage", "Покупка успешно завершена! Игра добавлена в вашу библиотеку.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/store/game/" + gameId;
    }

    @PostMapping("/store/wishlist/toggle/{gameId}")
    public String toggleWishlist(
            @PathVariable int gameId,
            @AuthenticationPrincipal AccountPrincipal principal,
            RedirectAttributes redirectAttributes) {
        int userId = principal.getId();
        try {
            storeService.toggleWishlist(userId, gameId);
            redirectAttributes.addFlashAttribute("successMessage", "Список желаемого обновлён.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/store/game/" + gameId;
    }

    @GetMapping("/store/wallet")
    public String showWallet(@AuthenticationPrincipal AccountPrincipal principal, Model model) {
        model.addAttribute("walletForm", new WalletTopUpForm());
        model.addAttribute("walletTransactions", storeService.getWalletTransactions(principal.getId()));
        return "wallet";
    }

    @GetMapping("/transactions")
    public String showTransactions(@AuthenticationPrincipal AccountPrincipal principal, Model model) {
        model.addAttribute("transactions", storeService.getTransactionHistory(principal.getId()));
        return "transactions";
    }

    @PostMapping("/store/wallet/topup")
    public String topUpWallet(@AuthenticationPrincipal AccountPrincipal principal,
                              @Valid @ModelAttribute("walletForm") WalletTopUpForm form,
                              BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("walletTransactions", storeService.getWalletTransactions(principal.getId()));
            return "wallet";
        }
        try {
            storeService.topUpWallet(principal.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Пополнение успешно зарегистрировано. Это демонстрационная оплата.");
            return "redirect:/store";
        } catch (BusinessRuleException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("walletTransactions", storeService.getWalletTransactions(principal.getId()));
            return "wallet";
        }
    }

    @GetMapping("/store/library")
    public String showLibrary(@AuthenticationPrincipal AccountPrincipal principal, Model model) {
        int userId = principal.getId();
        model.addAttribute("libraryGames", storeService.getUserLibrary(userId));
        model.addAttribute("wishlistGames", storeService.getUserWishlist(userId));
        return "library";
    }

    @PostMapping("/store/game/{gameId}/review")
    public String addReview(
            @PathVariable int gameId,
            @AuthenticationPrincipal AccountPrincipal principal,
            @Valid @ModelAttribute ReviewForm reviewForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        int userId = principal.getId();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", bindingResult.getFieldError().getDefaultMessage());
            return "redirect:/store/game/" + gameId;
        }
        try {
            storeService.addReview(userId, gameId, reviewForm.getScore(), reviewForm.getComment());
            redirectAttributes.addFlashAttribute("successMessage", "Отзыв опубликован! Рейтинг игры обновлён.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/store/game/" + gameId;
    }

    @PostMapping("/store/game/{gameId}/review/{reviewId}/delete")
    public String deleteReview(
            @PathVariable int gameId,
            @PathVariable int reviewId,
            @AuthenticationPrincipal AccountPrincipal principal,
            RedirectAttributes redirectAttributes) {
        boolean admin = principal.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (storeService.deleteReview(reviewId, gameId, principal.getId(), admin)) {
            redirectAttributes.addFlashAttribute("successMessage", "Отзыв удалён.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Можно удалить только свой отзыв.");
        }
        return "redirect:/store/game/" + gameId;
    }
}