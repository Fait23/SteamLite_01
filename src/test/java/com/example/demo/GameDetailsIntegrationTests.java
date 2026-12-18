package com.example.demo;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GameDetailsIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void rendersDiscountedGameWithThemeAndGallery() throws Exception {
        MockHttpSession session = loginAsSeedUser();
        String html = mockMvc.perform(get("/store/game/1").session(session))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andReturn().getResponse().getContentAsString();

        assertThat(html)
                .contains("https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css")
                .contains("href=\"/css/steam-theme.css\"")
                .contains("Cyberpunk 2077")
                .contains("steam-discount-box")
                .contains("50</span>%")
                .contains("59.99")
                .contains("30.00")
                .contains("https://cdn.cloudflare.steamstatic.com/steam/apps/1091500/header.jpg")
                .contains("this.onerror=null;this.src=&#39;/images/screenshot-placeholder.svg&#39;")
                .contains("id=\"mainScreenshot\"")
                .contains("screenshot-gallery-thumbnail  active")
                .contains("data-image-alt=\"Cyberpunk 2077 — скриншот 2\"")
                .contains("https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/ss_2f649b68d579bf87011487d29bc4ccbfdd97d34f.1920x1080.jpg?t=1794474878")
                .contains("https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/900f9bda156599fcd235f08ffb64667f9baa1afe/ss_900f9bda156599fcd235f08ffb64667f9baa1afe.1920x1080.jpg?t=1794474878")
                .contains("Похожие игры")
                .contains("♡ В желаемое");
    }

    @Test
    void rendersWishlistedOwnedAndFreeGameStates() throws Exception {
        MockHttpSession session = loginAsSeedUser();
        String wishlistedHtml = mockMvc.perform(get("/store/game/3").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(wishlistedHtml).contains("♥ В желаемом");

        String ownedHtml = mockMvc.perform(get("/store/game/2").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(ownedHtml)
                .contains("The Witcher 3: Wild Hunt")
                .contains("Эталонная RPG")
                .contains("Ваш отзыв");

        String freeHtml = mockMvc.perform(get("/store/game/5").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(freeHtml).contains("Бесплатно");
    }

    @Test
    void servesThemeStylesheet() throws Exception {
        mockMvc.perform(get("/css/steam-theme.css"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/css"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("--steam-bg")));
    }

    @Test
    void rendersReviewFormWithStackedSubmitButtonAndCsrfToken() throws Exception {
        String html = mockMvc.perform(get("/store/game/{gameId}", gameId("Cyberpunk 2077"))
                        .session(loginAsSeedUser()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html)
                .contains("class=\"review-form-fields\"")
                .contains("id=\"reviewScore\"")
                .contains("type=\"number\"")
                .contains("min=\"1\"")
                .contains("max=\"5\"")
                .contains("id=\"reviewComment\"")
                .contains("name=\"_csrf\"")
                .contains("class=\"btn btn-info fw-semibold review-form-submit mt-3\"")
                .contains("Опубликовать");
        assertThat(html.indexOf("class=\"review-form-fields\""))
                .isLessThan(html.indexOf("review-form-submit"));
    }

    @Test
    void resolvesLocalImagesFromApplicationRootAndLeavesExternalUrlsUnchanged() throws Exception {
        jdbcTemplate.update("UPDATE games SET cover_url = ?, screenshot_1 = ? WHERE id = 1",
                "/images/test-cover.jpg", "images/test-screenshot.jpg");

        String html = mockMvc.perform(get("/demo/store/game/1")
                        .contextPath("/demo")
                        .servletPath("/store/game/1")
                        .session(loginAsSeedUser()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html)
                .contains("src=\"/demo/images/test-cover.jpg\"")
                .contains("src=\"/demo/images/test-screenshot.jpg\"")
                .contains("this.onerror=null;this.src=&#39;/demo/images/screenshot-placeholder.svg&#39;")
                .contains("src=\"https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/900f9bda156599fcd235f08ffb64667f9baa1afe/ss_900f9bda156599fcd235f08ffb64667f9baa1afe.1920x1080.jpg?t=1794474878\"");
    }

    @Test
    void omitsGalleryWhenScreenshotsAreMissingOrBlank() throws Exception {
        jdbcTemplate.update("UPDATE games SET screenshot_1 = ?, screenshot_2 = NULL WHERE id = 1", "");

        String html = mockMvc.perform(get("/store/game/1").session(loginAsSeedUser()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html)
                .doesNotContain("Скриншоты геймплея")
                .doesNotContain("class=\"screenshot-thumb\"");
    }

    @Test
    void rendersSingleScreenshotAsPreviewAndOneThumbnail() throws Exception {
        jdbcTemplate.update("UPDATE games SET screenshot_2 = NULL WHERE id = 1");

        String html = mockMvc.perform(get("/store/game/1").session(loginAsSeedUser()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html)
                .contains("id=\"mainScreenshot\"")
                .contains("screenshot-gallery-thumbnail  active")
                .doesNotContain("data-image-alt=\"Cyberpunk 2077 — скриншот 2\"");
    }

    @Test
    void authenticatedNonOwnerCanSubmitReviewAndRatingIsStoredOnLegacyTenPointScale() throws Exception {
        int gameId = gameId("Cyberpunk 2077");
        int userId = jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?", Integer.class,
                "daniar@alatoo.edu.kg");
        jdbcTemplate.update("DELETE FROM reviews WHERE game_id = ?", gameId);

        mockMvc.perform(post("/store/game/{gameId}/review", gameId)
                        .session(loginAsSeedUser())
                        .with(csrf())
                        .param("score", "4")
                        .param("comment", "Отличная история и мир."))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbcTemplate.queryForObject("SELECT score FROM reviews WHERE game_id = ? AND user_id = ?",
                Integer.class, gameId, userId)).isEqualTo(8);

        String html = mockMvc.perform(get("/store/game/{gameId}", gameId).session(loginAsSeedUser()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(html)
                .contains("Обзоры пользователей (<span>1</span>)")
                .contains("daniar")
                .contains("Отличная история и мир.")
                .contains("★★★★☆")
                .contains("4.0 / 5")
                .contains("name=\"_csrf\"")
                .contains("datetime=");
    }

    @Test
    void reviewRejectsInvalidRatingsAndBlankComments() throws Exception {
        int unownedGameId = gameId("Cyberpunk 2077");
        int ownedGameId = gameId("The Witcher 3: Wild Hunt");
        int userId = jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?", Integer.class,
                "daniar@alatoo.edu.kg");
        jdbcTemplate.update("DELETE FROM reviews WHERE user_id = ? AND game_id IN (?, ?)",
                userId, unownedGameId, ownedGameId);
        MockHttpSession session = loginAsSeedUser();

        mockMvc.perform(post("/store/game/{gameId}/review", unownedGameId)
                        .session(session).with(csrf()).param("score", "5").param("comment", "Мой отзыв"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/store/game/{gameId}/review", ownedGameId)
                        .session(session).with(csrf()).param("score", "6").param("comment", "Слишком высокая оценка"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/store/game/{gameId}/review", ownedGameId)
                        .session(session).with(csrf()).param("score", "5").param("comment", "   "))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reviews WHERE user_id = ? AND game_id IN (?, ?)",
                Integer.class, userId, unownedGameId, ownedGameId)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject("SELECT score FROM reviews WHERE user_id = ? AND game_id = ?",
                Integer.class, userId, unownedGameId)).isEqualTo(10);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reviews WHERE user_id = ? AND game_id = ?",
                Integer.class, userId, ownedGameId)).isZero();
    }

    @Test
    void rendersSeededReviewsNewestFirstWithGuestPromptAndAverage() throws Exception {
        String html = mockMvc.perform(get("/store/game/{gameId}", gameId("Zenless Zone Zero")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html)
                .contains("Обзоры пользователей (<span>2</span>)")
                .contains("3.5 / 5")
                .contains("pixel_anna")
                .contains("oleg_play")
                .contains("Войдите, чтобы оставить отзыв")
                .doesNotContain("Удалить")
                .doesNotContain("id=\"reviewScore\"");
        assertThat(html.indexOf("oleg_play")).isLessThan(html.indexOf("pixel_anna"));

        String userHtml = mockMvc.perform(get("/store/game/{gameId}", gameId("Zenless Zone Zero"))
                        .session(loginAsSeedUser()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(userHtml).doesNotContain("Удалить");

        String adminHtml = mockMvc.perform(get("/store/game/{gameId}", gameId("Zenless Zone Zero"))
                        .session(loginAs("admin@steamlite.com", "Admin123!")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(adminHtml).contains("Удалить");
    }

    @Test
    void reviewDeletionRequiresCsrfAndAllowsOnlyAuthorOrAdmin() throws Exception {
        int gameId = gameId("Cyberpunk 2077");
        int daniarId = userId("daniar@alatoo.edu.kg");
        int annaId = userId("anna.review@steamlite.invalid");
        jdbcTemplate.update("DELETE FROM reviews WHERE user_id = ? AND game_id = ?", daniarId, gameId);
        jdbcTemplate.update("INSERT INTO reviews (game_id, user_id, score, comment) VALUES (?, ?, ?, ?)",
                gameId, daniarId, 8, "Собственный тестовый отзыв");
        int ownReviewId = reviewId(gameId, daniarId);
        int seededReviewId = reviewId(gameId, annaId);

        mockMvc.perform(post("/store/game/{gameId}/review/{reviewId}/delete", gameId, ownReviewId)
                        .session(loginAsSeedUser()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/store/game/{gameId}/review/{reviewId}/delete", gameId, ownReviewId)
                        .session(loginAs("alex@example.com", "User123!")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reviews WHERE id = ?",
                Integer.class, ownReviewId)).isEqualTo(1);

        mockMvc.perform(post("/store/game/{gameId}/review/{reviewId}/delete", gameId, ownReviewId)
                        .session(loginAsSeedUser()).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reviews WHERE id = ?",
                Integer.class, ownReviewId)).isZero();

        mockMvc.perform(post("/store/game/{gameId}/review/{reviewId}/delete", gameId, seededReviewId)
                        .session(loginAs("admin@steamlite.com", "Admin123!")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reviews WHERE id = ?",
                Integer.class, seededReviewId)).isZero();
    }

    @Test
    void recommendationsAreApprovedSameGenreExcludedAndLimitedToFour() throws Exception {
        int currentGameId = gameId("Cyberpunk 2077");
        List<Integer> candidateIds = jdbcTemplate.queryForList(
                "SELECT id FROM games WHERE id <> ? ORDER BY id LIMIT 6", Integer.class, currentGameId);
        String pendingTitle = jdbcTemplate.queryForObject("SELECT title FROM games WHERE id = ?", String.class,
                candidateIds.get(5));
        jdbcTemplate.update("UPDATE games SET category = 'Gallery Test' WHERE id = ?", currentGameId);
        for (int index = 0; index < candidateIds.size(); index++) {
            jdbcTemplate.update("UPDATE games SET category = 'Gallery Test', status = ? WHERE id = ?",
                    index < 5 ? "APPROVED" : "PENDING", candidateIds.get(index));
        }

        String html = mockMvc.perform(get("/store/game/{gameId}", currentGameId).session(loginAsSeedUser()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        int sectionStart = html.indexOf("id=\"similarGamesHeading\"");
        int sectionEnd = html.indexOf("</section>", sectionStart);
        String recommendations = html.substring(sectionStart, sectionEnd);

        assertThat(recommendations)
                .contains("Похожие игры")
                .contains("Gallery Test")
                .doesNotContain(pendingTitle)
                .doesNotContain("Cyberpunk 2077");
        assertThat(recommendations.split("similar-game-card", -1)).hasSize(5);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM games WHERE id = ? AND status = 'APPROVED'",
                Integer.class, currentGameId)).isEqualTo(1);
    }

    @Test
    void anonymousVisitorCanBrowseGameDetailsWithoutAccountSwitching() throws Exception {
        String html = mockMvc.perform(get("/store/game/1").param("userId", "3"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(html)
                .contains("Cyberpunk 2077")
                .contains("Войдите, чтобы купить")
                .doesNotContain("АДМИН-ПАНЕЛЬ")
                .doesNotContain("name=\"userId\"");
    }

    private MockHttpSession loginAsSeedUser() throws Exception {
        return loginAs("daniar@alatoo.edu.kg", "User123!");
    }

    private MockHttpSession loginAs(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/login").with(csrf())
                        .param("email", email)
                        .param("password", password))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private int userId(String email) {
        return jdbcTemplate.queryForObject("SELECT id FROM users WHERE email = ?", Integer.class, email);
    }

    private int reviewId(int gameId, int userId) {
        return jdbcTemplate.queryForObject("SELECT id FROM reviews WHERE game_id = ? AND user_id = ?",
                Integer.class, gameId, userId);
    }

    private int gameId(String title) {
        return jdbcTemplate.queryForObject("SELECT id FROM games WHERE title = ?", Integer.class, title);
    }
}