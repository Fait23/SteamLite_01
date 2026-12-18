package com.example.demo;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityWalletIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void registrationCreatesOnlyUserRoleAndLoginEstablishesSession() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String username = "new_user_" + suffix;
        String email = suffix + "@example.com";

        mockMvc.perform(post("/register").with(csrf())
                        .param("username", username)
                        .param("email", email)
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        assertThat(jdbcTemplate.queryForObject("SELECT role FROM users WHERE email = ?", String.class, email))
                .isEqualTo("USER");
        String passwordHash = jdbcTemplate.queryForObject(
                "SELECT password_hash FROM users WHERE email = ?", String.class, email);
        assertThat(passwordHash).startsWith("$2").isNotEqualTo("StrongPass1!");

        MockHttpSession session = login(email, "StrongPass1!");
        mockMvc.perform(get("/store").session(session))
                .andExpect(status().isOk());
    }

    @Test
    void registrationRejectsShortPasswordsAndDuplicateIdentifiers() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "valid_user_" + suffix)
                        .param("email", suffix + "@example.com")
                        .param("password", "short")
                        .param("confirmPassword", "short"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "DANIAR_DEV")
                        .param("email", suffix + "@example.com")
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "another_user_" + suffix)
                        .param("email", "DANIAR@ALATOO.EDU.KG")
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!"))
                .andExpect(status().isOk());
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, suffix + "@example.com")).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, "another_user_" + suffix)).isZero();
    }

    @Test
    void seededAdminCanAuthenticateByEmailAndUserCannotAccessAdmin() throws Exception {
        MockHttpSession adminSession = login("admin@steamlite.com", "Admin123!");
        mockMvc.perform(get("/admin").session(adminSession))
                .andExpect(status().isOk());
        String adminStoreHtml = mockMvc.perform(get("/store").session(adminSession))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(adminStoreHtml).contains("АДМИН-ПАНЕЛЬ");

        MockHttpSession userSession = login("daniar@alatoo.edu.kg", "User123!");
        String storeHtml = mockMvc.perform(get("/store").session(userSession).param("userId", "3"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(storeHtml).doesNotContain("АДМИН-ПАНЕЛЬ");
        assertThat(storeHtml).contains("250.00").doesNotContain("name=\"userId\"");

        mockMvc.perform(get("/admin").session(userSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/games").with(csrf()).session(userSession)
                        .contentType("application/json").content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/games/save").with(csrf()).session(userSession)
                        .param("title", "Not allowed"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void logoutInvalidatesTheAuthenticatedSession() throws Exception {
        MockHttpSession session = login("daniar@alatoo.edu.kg", "User123!");
        mockMvc.perform(post("/logout").with(csrf()).session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));

        mockMvc.perform(get("/store/library"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void rejectsInvalidWalletAmountAndRecordsPromoBonusAtomically() throws Exception {
        MockHttpSession session = login("daniar@alatoo.edu.kg", "User123!");
        double originalBalance = jdbcTemplate.queryForObject(
                "SELECT balance FROM users WHERE email = ?", Double.class, "daniar@alatoo.edu.kg");

        mockMvc.perform(post("/store/wallet/topup").with(csrf()).session(session)
                        .param("amount", "500.01")
                        .param("paymentMethod", "CARD")
                        .param("cardLastFour", "4242"))
                .andExpect(status().isOk());
        assertThat(jdbcTemplate.queryForObject(
                "SELECT balance FROM users WHERE email = ?", Double.class, "daniar@alatoo.edu.kg"))
                .isEqualTo(originalBalance);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM wallet_transactions", Integer.class)).isZero();

        mockMvc.perform(post("/store/wallet/topup").with(csrf()).session(session)
                        .param("amount", "10.00")
                        .param("paymentMethod", "CARD")
                        .param("cardLastFour", "42"))
                .andExpect(status().isOk());
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM wallet_transactions", Integer.class)).isZero();

        mockMvc.perform(post("/store/wallet/topup").with(csrf()).session(session)
                        .param("amount", "10.00")
                        .param("paymentMethod", "PROMO")
                        .param("promoCode", "WELCOME20"))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbcTemplate.queryForObject(
                "SELECT balance FROM users WHERE email = ?", Double.class, "daniar@alatoo.edu.kg"))
                .isEqualTo(originalBalance + 30.0);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM wallet_transactions WHERE user_id = 1 AND amount = 10.00 AND bonus = 20.00",
                Integer.class)).isEqualTo(1);

        mockMvc.perform(post("/store/wallet/topup").with(csrf()).session(session)
                        .param("amount", "10.00")
                        .param("paymentMethod", "PROMO")
                        .param("promoCode", "WELCOME20"))
                .andExpect(status().isOk());
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM wallet_transactions", Integer.class)).isEqualTo(1);

        mockMvc.perform(post("/store/wallet/topup").with(csrf()).session(session)
                        .param("amount", "5.00")
                        .param("paymentMethod", "CARD")
                        .param("cardLastFour", "4242"))
                .andExpect(status().is3xxRedirection());
        assertThat(jdbcTemplate.queryForObject(
                "SELECT balance FROM users WHERE email = ?", Double.class, "daniar@alatoo.edu.kg"))
                .isEqualTo(originalBalance + 35.0);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT card_last_four FROM wallet_transactions WHERE payment_method = 'CARD'", String.class))
                .isEqualTo("4242");

        String walletHtml = mockMvc.perform(get("/store/wallet").session(session))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(walletHtml).contains("•••• •••• ••••").contains("WELCOME20")
                .contains("Карта •••• 4242").contains("data-amount=\"100\"");
    }

    @Test
    void quickViewPurchaseUsesRenderedCsrfTokenAndRejectsInsufficientBalance() throws Exception {
        int userId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?", Integer.class, "daniar@alatoo.edu.kg");
        jdbcTemplate.update("UPDATE users SET balance = 0 WHERE id = ?", userId);
        MockHttpSession session = login("daniar@alatoo.edu.kg", "User123!");

        MvcResult storeResult = mockMvc.perform(get("/store").session(session))
                .andExpect(status().isOk()).andReturn();
        String storeHtml = storeResult.getResponse().getContentAsString();
        assertThat(storeHtml).contains("id=\"qvBuyForm\"")
                .contains("const gameBuyBase = \"\\/store\\/buy\\/\"")
                .contains("buyForm.action = gameBuyBase + id;");
        Matcher csrfMatcher = Pattern.compile(
                "id=\"qvBuyForm\"[^>]*>\\s*<input[^>]*name=\"_csrf\" value=\"([^\"]+)\"")
                .matcher(storeHtml);
        assertThat(csrfMatcher.find()).isTrue();

        MvcResult purchaseResult = mockMvc.perform(post("/store/buy/1").session(session)
                        .param("_csrf", csrfMatcher.group(1)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/store/game/1")).andReturn();
        assertThat(purchaseResult.getFlashMap().get("errorMessage"))
                .isEqualTo("Недостаточно средств на балансе");

        assertThat(jdbcTemplate.queryForObject(
                "SELECT balance FROM users WHERE id = ?", Double.class, userId)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_library WHERE user_id = ? AND game_id = 1", Integer.class, userId))
                .isZero();

        String detailsHtml = mockMvc.perform(get("/store/game/1").session(session))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(detailsHtml).contains("id=\"buyNowButton\" type=\"submit\" class=\"btn btn-steam-green px-4 py-2\" disabled=\"disabled\"");
    }

    @Test
    void quickViewPurchaseDebitsBalanceAndAddsGameWhenFundsAreSufficient() throws Exception {
        int userId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?", Integer.class, "daniar@alatoo.edu.kg");
        jdbcTemplate.update("UPDATE users SET balance = 30.00 WHERE id = ?", userId);
        MockHttpSession session = login("daniar@alatoo.edu.kg", "User123!");

        String storeHtml = mockMvc.perform(get("/store").session(session))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        Matcher csrfMatcher = Pattern.compile(
                "id=\"qvBuyForm\"[^>]*>\\s*<input[^>]*name=\"_csrf\" value=\"([^\"]+)\"")
                .matcher(storeHtml);
        assertThat(csrfMatcher.find()).isTrue();

        mockMvc.perform(post("/store/buy/1").session(session).param("_csrf", csrfMatcher.group(1)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/store/game/1"));

        assertThat(jdbcTemplate.queryForObject(
                "SELECT balance FROM users WHERE id = ?", Double.class, userId)).isZero();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_library WHERE user_id = ? AND game_id = 1", Integer.class, userId))
                .isEqualTo(1);
    }

    @Test
    void walletTopUpRefreshesDatabaseAndNavbarBalanceForExistingSession() throws Exception {
        int userId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?", Integer.class, "daniar@alatoo.edu.kg");
        jdbcTemplate.update("UPDATE users SET balance = 0 WHERE id = ?", userId);
        MockHttpSession session = login("daniar@alatoo.edu.kg", "User123!");

        mockMvc.perform(post("/store/wallet/topup").with(csrf()).session(session)
                        .param("amount", "25.00")
                        .param("paymentMethod", "CARD")
                        .param("cardLastFour", "4242"))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbcTemplate.queryForObject(
                "SELECT balance FROM users WHERE id = ?", Double.class, userId)).isEqualTo(25.0);
        String storeHtml = mockMvc.perform(get("/store").session(session))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String walletHtml = mockMvc.perform(get("/store/wallet").session(session))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(storeHtml).contains("25.00").doesNotContain("250.00");
        assertThat(walletHtml).contains("25.00").doesNotContain("250.00");
    }

    @Test
    void screenshotHasLocalFallbackForBrokenExternalImage() throws Exception {
        jdbcTemplate.update("UPDATE games SET screenshot_1 = ? WHERE id = 1", "https://broken.example/image.jpg");
        MockHttpSession session = login("daniar@alatoo.edu.kg", "User123!");

        String html = mockMvc.perform(get("/store/game/1").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html)
                .contains("https://broken.example/image.jpg")
                .contains("/images/screenshot-placeholder.svg");

        mockMvc.perform(get("/images/screenshot-placeholder.svg"))
                .andExpect(status().isOk());
    }

    private MockHttpSession login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/login").with(csrf())
                        .param("email", email)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        HttpSession session = result.getRequest().getSession(false);
        assertThat(session).isNotNull();
        return (MockHttpSession) session;
    }
}