package com.example.demo.controller;

import com.example.demo.model.AccountPrincipal;
import com.example.demo.model.User;
import com.example.demo.service.StoreService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class GlobalModelAttributes {
    private final StoreService storeService;

    public GlobalModelAttributes(StoreService storeService) {
        this.storeService = storeService;
    }

    @ModelAttribute
    public void addAccountAttributes(@AuthenticationPrincipal AccountPrincipal principal, Model model) {
        User user = principal == null ? null : storeService.getUserById(principal.getId());
        model.addAttribute("currentUser", user);
        model.addAttribute("isAdmin", principal != null && principal.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())));
    }
}