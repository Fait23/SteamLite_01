package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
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
class CatalogTransactionIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void catalogPaginatesTwelveGamesAndPreservesFiltersOnNavigation() throws Exception {
        jdbcTemplate.update("UPDATE games SET category = ? WHERE status = 'APPROVED'", "Catalog fixture");

        String rootPage = mockMvc.perform(get("/").param("genre", "Catalog fixture"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String firstPage = mockMvc.perform(get("/store").param("genre", "Catalog fixture"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String secondPage = mockMvc.perform(get("/store")
                        .param("page", "1")
                        .param("platform", "ALL")
                        .param("search", "")
                        .param("genre", "Catalog fixture")
                        .param("free", "false")
                        .param("discounted", "false")
                        .param("sort", "rating-desc"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String lastPage = mockMvc.perform(get("/store")
                        .param("page", "999")
                        .param("genre", "Catalog fixture"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(gameTitles(rootPage)).hasSize(12);
        assertThat(gameTitles(firstPage)).hasSize(12);
        assertThat(gameTitles(secondPage)).hasSize(12).doesNotContainAnyElementsOf(gameTitles(firstPage));
        assertThat(gameTitles(lastPage)).hasSize(4);
        assertThat(secondPage)
                .contains("page=0")
                .contains("platform=ALL")
                .contains("search=")
                .contains("genre=Catalog%20fixture")
                .contains("free=false")
                .contains("discounted=false")
                .contains("sort=rating-desc")
                .contains("name=\"genre\" value=\"Catalog fixture\"");
    }

    @Test
    void catalogFiltersAndSortsByEffectivePriceRatingAndReleaseYear() throws Exception {
        String marker = "catalog-" + UUID.randomUUID().toString().substring(0, 8);
        int publisherId = jdbcTemplate.queryForObject(
                "SELECT id FROM publishers WHERE name = ?", Integer.class, "Valve Corporation");
        insertGame(publisherId, marker + " Free", 0.00, 0, 7.0, 2022, marker);
        insertGame(publisherId, marker + " Discount", 20.00, 50, 9.0, 2023, marker);
        insertGame(publisherId, marker + " Full", 15.00, 0, 8.0, 2024, marker);

        assertThat(gameTitles(catalogPage(marker, "price-asc", false)))
                .containsExactly(marker + " Free", marker + " Discount", marker + " Full");
        assertThat(gameTitles(catalogPage(marker, "price-desc", false)))
                .containsExactly(marker + " Full", marker + " Discount", marker + " Free");
        assertThat(gameTitles(catalogPage(marker, "rating-desc", false)))
                .containsExactly(marker + " Discount", marker + " Full", marker + " Free");
        assertThat(gameTitles(catalogPage(marker, "featured", false)))
                .containsExactly(marker + " Discount", marker + " Full", marker + " Free");
        assertThat(gameTitles(catalogPage(marker, "newest", false)))
                .containsExactly(marker + " Full", marker + " Discount", marker + " Free");
        assertThat(gameTitles(catalogPage(marker, "price-asc", true)))
                .containsExactly(marker + " Free");
    }

    @Test
    void storefrontShowcaseIsIndependentOfCatalogFiltersAndUsesTopRatedAndDiscountedGames() throws Exception {
        String marker = "showcase-" + UUID.randomUUID().toString().substring(0, 8);
        jdbcTemplate.update("UPDATE games SET rating = 0, discount_percent = 0 WHERE status = 'APPROVED'");
        int publisherId = jdbcTemplate.queryForObject(
                "SELECT id FROM publishers WHERE name = ?", Integer.class, "Valve Corporation");
        for (int index = 1; index <= 6; index++) {
            insertGame(publisherId, marker + " Featured " + index, 30.00, 0,
                    10.0 - index / 10.0, 2020 + index, "Action");
        }
        for (int index = 1; index <= 5; index++) {
            insertGame(publisherId, marker + " Offer " + index, 40.00, index * 10,
                    5.0 + index / 10.0, 2020 + index, "RPG");
        }

        String html = mockMvc.perform(get("/store").param("search", "no-storefront-result"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(gameTitles(html)).isEmpty();
        assertThat(featuredTitles(html)).containsExactly(
                marker + " Featured 1", marker + " Featured 2", marker + " Featured 3",
                marker + " Featured 4", marker + " Featured 5");
        assertThat(offerTitles(html)).containsExactly(
                marker + " Offer 5", marker + " Offer 4", marker + " Offer 3", marker + " Offer 2");
        assertThat(html)
                .contains("id=\"featuredIndicators\"")
                .contains("class=\"hero-shot-trigger\"")
                .contains("data-screenshot=\"/images/screenshot-placeholder.svg\"")
                .contains("Специальные предложения")
                .contains("Просмотр по категориям")
                .contains("genre=Action")
                .contains("genre=RPG")
                .contains("genre=Strategy")
                .contains("genre=Indie")
                .contains("href=\"/store/library\"")
                .contains("href=\"/transactions\"")
                .contains("Steam Lite");
        assertThat(mockMvc.perform(get("/store").param("genre", "Action"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString())
                .contains(marker + " Featured 1");
    }

    @Test
    void showcaseHandlesSingleFeaturedGameAndNoDiscountedOffers() throws Exception {
        jdbcTemplate.update("UPDATE games SET status = 'PENDING'");
        int publisherId = jdbcTemplate.queryForObject(
                "SELECT id FROM publishers WHERE name = ?", Integer.class, "Valve Corporation");
        insertGame(publisherId, "single-showcase-" + UUID.randomUUID().toString().substring(0, 8),
                0.00, 0, 8.0, 2025, "Indie");

        String html = mockMvc.perform(get("/store"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(featuredTitles(html)).hasSize(1);
        assertThat(offerTitles(html)).isEmpty();
        assertThat(html)
                .contains("id=\"heroPrev\"")
                .contains("id=\"heroNext\"")
                .contains("data-bs-slide-to=\"0\"")
                .doesNotContain("Специальные предложения");
    }

    @Test
    void ownedCatalogGamesShowLibraryBadgeOnlyForTheirOwner() throws Exception {
        String title = "owned-badge-" + UUID.randomUUID().toString().substring(0, 8);
        int publisherId = jdbcTemplate.queryForObject(
                "SELECT id FROM publishers WHERE name = ?", Integer.class, "Valve Corporation");
        insertGame(publisherId, title, 19.99, 0, 10.0, 2025, "Indie");
        int gameId = jdbcTemplate.queryForObject("SELECT id FROM games WHERE title = ?", Integer.class, title);
        int userId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?", Integer.class, "daniar@alatoo.edu.kg");
        jdbcTemplate.update("INSERT INTO user_library (user_id, game_id, purchase_price) VALUES (?, ?, ?)",
                userId, gameId, 19.99);

        String anonymousHtml = mockMvc.perform(get("/store").param("search", title))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String ownedHtml = mockMvc.perform(get("/store").param("search", title)
                        .session(login("daniar@alatoo.edu.kg", "User123!")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(anonymousHtml).doesNotContain("catalog-owned-game-badge");
        assertThat(ownedHtml).contains("catalog-owned-game-badge", "В библиотеке");
    }

    @Test
    void priceFilterLinksAreExclusiveAndPreserveOtherCatalogFilters() throws Exception {
        String marker = "price-links-" + UUID.randomUUID().toString().substring(0, 8);
        String genre = marker + " Genre";
        int publisherId = jdbcTemplate.queryForObject(
                "SELECT id FROM publishers WHERE name = ?", Integer.class, "Valve Corporation");
        insertGame(publisherId, marker + " Free", 0.00, 0, 7.0, 2022, genre);
        insertGame(publisherId, marker + " Discount", 20.00, 50, 9.0, 2023, genre);
        insertGame(publisherId, marker + " Full", 15.00, 0, 8.0, 2024, genre);

        String filteredPage = mockMvc.perform(get("/store")
                        .param("platform", "PC")
                        .param("search", marker)
                        .param("genre", genre)
                        .param("free", "false")
                        .param("discounted", "true")
                        .param("sort", "rating-desc"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String allHref = hrefForLabel(filteredPage, "Все");
        String freeHref = hrefForLabel(filteredPage, "Бесплатно");
        String discountedHref = hrefForLabel(filteredPage, "Со скидкой");
        assertThat(allHref)
                .contains("platform=PC", "search=" + marker, "genre=" + marker + "%20Genre",
                        "free=false", "discounted=false", "sort=rating-desc");
        assertThat(freeHref)
                .contains("platform=PC", "search=" + marker, "genre=" + marker + "%20Genre",
                        "free=true", "discounted=false", "sort=rating-desc");
        assertThat(discountedHref)
                .contains("platform=PC", "search=" + marker, "genre=" + marker + "%20Genre",
                        "free=false", "discounted=true", "sort=rating-desc");

        assertThat(gameTitles(mockMvc.perform(get(URI.create("http://localhost" + allHref)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()))
                .containsExactlyInAnyOrder(marker + " Free", marker + " Discount", marker + " Full");
        assertThat(gameTitles(mockMvc.perform(get(URI.create("http://localhost" + freeHref)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()))
                .containsExactly(marker + " Free");
        assertThat(gameTitles(mockMvc.perform(get(URI.create("http://localhost" + discountedHref)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()))
                .containsExactly(marker + " Discount");

        String conflictingFlagsPage = mockMvc.perform(get("/store")
                        .param("platform", "PC")
                        .param("search", marker)
                        .param("genre", genre)
                        .param("free", "true")
                        .param("discounted", "true")
                        .param("sort", "rating-desc"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(gameTitles(conflictingFlagsPage)).containsExactly(marker + " Free");
        assertThat(conflictingFlagsPage)
                .contains("name=\"free\" value=\"true\"")
                .contains("name=\"discounted\" value=\"false\"");
    }

    @Test
    void genreLinksPreservePriceAndOtherFiltersAndToggleTheActiveGenreOff() throws Exception {
        String marker = "genre-links-" + UUID.randomUUID().toString().substring(0, 8);
        String genre = marker + " Genre";
        int publisherId = jdbcTemplate.queryForObject(
                "SELECT id FROM publishers WHERE name = ?", Integer.class, "Valve Corporation");
        insertGame(publisherId, marker + " Free", 0.00, 0, 7.0, 2022, genre);
        insertGame(publisherId, marker + " Discount", 20.00, 50, 9.0, 2023, genre);

        String noGenrePage = mockMvc.perform(get("/store")
                        .param("platform", "PC")
                        .param("search", marker)
                        .param("genre", "")
                        .param("free", "true")
                        .param("discounted", "false")
                        .param("sort", "price-desc"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String selectGenreHref = hrefForLabel(noGenrePage, genre);
        assertThat(selectGenreHref)
                .contains("platform=PC", "search=" + marker, "genre=" + marker + "%20Genre",
                        "free=true", "discounted=false", "sort=price-desc");
        assertThat(gameTitles(mockMvc.perform(get(URI.create("http://localhost" + selectGenreHref)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()))
                .containsExactly(marker + " Free");

        String activeGenrePage = mockMvc.perform(get("/store")
                        .param("platform", "PC")
                        .param("search", marker)
                        .param("genre", genre)
                        .param("free", "true")
                        .param("discounted", "false")
                        .param("sort", "price-desc"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String clearGenreHref = hrefForLabel(activeGenrePage, genre);
        assertThat(clearGenreHref)
                .contains("platform=PC", "search=" + marker, "genre=", "free=true",
                        "discounted=false", "sort=price-desc");
        assertThat(gameTitles(mockMvc.perform(get(URI.create("http://localhost" + clearGenreHref)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()))
                .containsExactly(marker + " Free");
    }

    @Test
    void transactionHistoryShowsOnlyTheAuthenticatedUsersWalletAndPurchaseRecords() throws Exception {
        MockHttpSession userSession = login("daniar@alatoo.edu.kg", "User123!");
        mockMvc.perform(post("/store/wallet/topup").with(csrf()).session(userSession)
                        .param("amount", "10.00")
                        .param("paymentMethod", "PROMO")
                        .param("promoCode", "WELCOME20"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/store/buy/1").with(csrf()).session(userSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/store/game/1"));

        String ownHistory = mockMvc.perform(get("/transactions").session(userSession))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(ownHistory)
                .contains("WELCOME20")
                .contains("Cyberpunk 2077")
                .contains("+$")
                .contains("-$");

        MockHttpSession otherSession = login("alex@example.com", "User123!");
        String otherHistory = mockMvc.perform(get("/transactions").session(otherSession)
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(otherHistory).doesNotContain("WELCOME20");
        mockMvc.perform(get("/transactions"))
                .andExpect(status().is3xxRedirection());
    }

    private String catalogPage(String marker, String sort, boolean freeOnly) throws Exception {
        return mockMvc.perform(get("/store")
                        .param("search", marker)
                        .param("genre", marker)
                        .param("sort", sort)
                        .param("free", Boolean.toString(freeOnly)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    private void insertGame(int publisherId, String title, double price, int discount,
                            double rating, int releaseYear, String category) {
        jdbcTemplate.update("""
                        INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating,
                            category, status, release_year, description, cover_url, screenshot_1, screenshot_2)
                        VALUES (?, 'PC', ?, ?, ?, ?, ?, 'APPROVED', ?, ?, ?, ?, ?)
                        """,
                publisherId, title, price, discount, rating, category, releaseYear,
                "Catalog integration fixture", "/images/screenshot-placeholder.svg",
                "/images/screenshot-placeholder.svg", "/images/screenshot-placeholder.svg");
    }

    private List<String> gameTitles(String html) {
        Matcher matcher = Pattern.compile("<div class=\"col game-item\"[^>]*data-title=\"([^\"]+)\"")
                .matcher(html);
        ArrayList<String> titles = new ArrayList<>();
        while (matcher.find()) {
            titles.add(matcher.group(1));
        }
        return titles;
    }

    private List<String> featuredTitles(String html) {
        return attributeValues(html, "data-featured-title");
    }

    private List<String> offerTitles(String html) {
        return attributeValues(html, "data-offer-title");
    }

    private List<String> attributeValues(String html, String attribute) {
        Matcher matcher = Pattern.compile("\\b" + Pattern.quote(attribute) + "=\\\"([^\\\"]+)\\\"")
                .matcher(html);
        ArrayList<String> values = new ArrayList<>();
        while (matcher.find()) {
            values.add(matcher.group(1));
        }
        return values;
    }

    private String hrefForLabel(String html, String label) {
        Matcher matcher = Pattern.compile("<a\\b[^>]*href=\"([^\"]*)\"[^>]*>\\s*" + Pattern.quote(label)
                        + "\\s*</a>", Pattern.DOTALL)
                .matcher(html);
        while (matcher.find()) {
            return matcher.group(1).replace("&amp;", "&");
        }
        throw new AssertionError("Catalog filter link not found for label: " + label);
    }

    private MockHttpSession login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/login").with(csrf())
                        .param("email", email)
                        .param("password", password))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}