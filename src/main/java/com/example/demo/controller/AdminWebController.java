package com.example.demo.controller;

import com.example.demo.exception.BusinessRuleException;
import com.example.demo.model.Game;
import com.example.demo.model.Publisher;
import com.example.demo.service.GameService;
import com.example.demo.service.StoreService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminWebController {

    private final GameService gameService;
    private final StoreService storeService;

    public AdminWebController(GameService gameService, StoreService storeService) {
        this.gameService = gameService;
        this.storeService = storeService;
    }

    @GetMapping
    public String showAdminDashboard(Model model) {
        populateDashboard(model, new Publisher());
        return "admin";
    }

    private void populateDashboard(Model model, Publisher newPublisher) {
        List<Game> allGames = gameService.getAllGames();
        long approvedCount = allGames.stream()
                .filter(g -> "APPROVED".equalsIgnoreCase(g.getStatus()))
                .count();

        model.addAttribute("games", allGames);
        model.addAttribute("publishers", storeService.getAllPublishers());
        model.addAttribute("totalGames", allGames.size());
        model.addAttribute("approvedCount", approvedCount);
        model.addAttribute("totalRevenue", storeService.getTotalRevenue());
        model.addAttribute("totalSales", storeService.getTotalSalesCount());
        model.addAttribute("newPublisher", newPublisher);
    }

    @GetMapping("/games/new")
    public String showNewGameForm(Model model) {
        Game game = new Game();
        game.setStatus("APPROVED");
        game.setRating(8.0);
        model.addAttribute("game", game);
        model.addAttribute("publishers", storeService.getAllPublishers());
        model.addAttribute("isEdit", false);
        return "game-form";
    }

    @PostMapping("/games/save")
    public String saveGame(@Valid @ModelAttribute("game") Game game, BindingResult bindingResult,
                           Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, game, false);
            return "game-form";
        }
        try {
            gameService.addGame(game);
            redirectAttributes.addFlashAttribute("successMessage", "Игра «" + game.getTitle() + "» успешно добавлена в каталог!");
        } catch (BusinessRuleException e) {
            model.addAttribute("errorMessage", e.getMessage());
            prepareForm(model, game, false);
            return "game-form";
        }
        return "redirect:/admin";
    }

    @GetMapping("/games/edit/{id}")
    public String showEditGameForm(@PathVariable int id, Model model) {
        model.addAttribute("game", gameService.getGameById(id));
        model.addAttribute("publishers", storeService.getAllPublishers());
        model.addAttribute("isEdit", true);
        return "game-form";
    }

    @PostMapping("/games/update/{id}")
    public String updateGame(@PathVariable int id, @Valid @ModelAttribute("game") Game game,
                             BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            game.setId(id);
            prepareForm(model, game, true);
            return "game-form";
        }
        try {
            gameService.updateGame(id, game);
            redirectAttributes.addFlashAttribute("successMessage", "Данные игры обновлены!");
        } catch (BusinessRuleException e) {
            model.addAttribute("errorMessage", e.getMessage());
            game.setId(id);
            prepareForm(model, game, true);
            return "game-form";
        }
        return "redirect:/admin";
    }

    @PostMapping("/games/toggle-status/{id}")
    public String toggleGameStatus(@PathVariable int id, RedirectAttributes redirectAttributes) {
        gameService.toggleApprovalStatus(id);
        redirectAttributes.addFlashAttribute("successMessage", "Статус публикации игры изменён.");
        return "redirect:/admin";
    }

    @PostMapping("/games/delete/{id}")
    public String deleteGame(@PathVariable int id, RedirectAttributes redirectAttributes) {
        gameService.deleteGame(id);
        redirectAttributes.addFlashAttribute("successMessage", "Игра удалена из базы данных.");
        return "redirect:/admin";
    }@PostMapping("/publishers/save")
    public String addPublisher(@Valid @ModelAttribute("newPublisher") Publisher publisher,
                               BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateDashboard(model, publisher);
            model.addAttribute("publisherValidationError", bindingResult.getFieldError().getDefaultMessage());
            return "admin";
        }
        try {
            storeService.addPublisher(publisher);
            redirectAttributes.addFlashAttribute("successMessage", "Издатель «" + publisher.getName() + "» зарегистрирован.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin";
    }

    private void prepareForm(Model model, Game game, boolean isEdit) {
        model.addAttribute("game", game);
        model.addAttribute("publishers", storeService.getAllPublishers());
        model.addAttribute("isEdit", isEdit);
    }
}