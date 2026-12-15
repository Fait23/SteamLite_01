
INSERT INTO publishers (name, country, founded_year) VALUES ('CD Projekt Red', 'Poland', 2002);
INSERT INTO publishers (name, country, founded_year) VALUES ('Valve Corporation', 'USA', 1996);
INSERT INTO publishers (name, country, founded_year) VALUES ('Sony Interactive', 'Japan', 1993);
INSERT INTO publishers (name, country, founded_year) VALUES ('Microsoft Xbox Studios', 'USA', 2000);
INSERT INTO publishers (name, country, founded_year) VALUES ('HoYoverse', 'Singapore', 2012);


INSERT INTO games (publisher_id, platform, title, price, rating, category, status, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES (1, 'PC', 'CyberStrike 2077', 59.99, 8.8, 'Action', 'APPROVED', 16, 70.0, NULL, FALSE, FALSE, NULL);

INSERT INTO games (publisher_id, platform, title, price, rating, category, status, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES (5, 'MOBILE', 'CandyCrush Saga', 0.0, 9.1, 'Puzzle', 'APPROVED', NULL, NULL, NULL, FALSE, TRUE, 150.0);

INSERT INTO games (publisher_id, platform, title, price, rating, category, status, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES (4, 'CONSOLE', 'Halo Infinite', 69.99, 9.5, 'Action', 'APPROVED', NULL, NULL, 'Xbox Series X', FALSE, FALSE, NULL);

INSERT INTO games (publisher_id, platform, title, price, rating, category, status, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES (2, 'PC', 'FreeMMO Arena', 0.0, 7.2, 'RPG', 'PENDING', 8, 30.0, NULL, FALSE, FALSE, NULL);

INSERT INTO games (publisher_id, platform, title, price, rating, category, status, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES (5, 'MOBILE', 'Genshin Impact', 0.0, 9.0, 'RPG', 'APPROVED', NULL, NULL, NULL, FALSE, TRUE, 3500.0);

INSERT INTO games (publisher_id, platform, title, price, rating, category, status, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES (3, 'CONSOLE', 'God of War Ragnarok', 49.99, 9.8, 'Action', 'APPROVED', NULL, NULL, 'PS5', TRUE, FALSE, NULL);

INSERT INTO games (publisher_id, platform, title, price, rating, category, status, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES (1, 'PC', 'The Witcher 3', 29.99, 9.9, 'RPG', 'APPROVED', 8, 50.0, NULL, FALSE, FALSE, NULL);

INSERT INTO games (publisher_id, platform, title, price, rating, category, status, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES (5, 'MOBILE', 'Flappy Bird Retro', 0.0, 6.5, 'Arcade', 'PENDING', NULL, NULL, NULL, FALSE, FALSE, 25.0);

INSERT INTO games (publisher_id, platform, title, price, rating, category, status, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES (3, 'CONSOLE', 'FC 25 Sports', 69.99, 7.4, 'Sports', 'APPROVED', NULL, NULL, 'PS5', FALSE, FALSE, NULL);

INSERT INTO games (publisher_id, platform, title, price, rating, category, status, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES (2, 'PC', 'Dota 2', 0.0, 8.9, 'MOBA', 'APPROVED', 4, 40.0, NULL, FALSE, FALSE, NULL);


INSERT INTO users (username, email, balance, role) VALUES ('daniar_dev', 'daniar@alatoo.edu.kg', 150.00, 'CUSTOMER');
INSERT INTO users (username, email, balance, role) VALUES ('alex_gamer', 'alex@example.com', 45.00, 'CUSTOMER');
INSERT INTO users (username, email, balance, role) VALUES ('admin_store', 'admin@steamlite.com', 0.00, 'ADMIN');


INSERT INTO user_library (user_id, game_id, purchase_price) VALUES (1, 7, 29.99);
INSERT INTO user_library (user_id, game_id, purchase_price) VALUES (1, 10, 0.00);
INSERT INTO user_library (user_id, game_id, purchase_price) VALUES (2, 1, 59.99);

INSERT INTO reviews (game_id, user_id, score, comment) VALUES (7, 1, 10, 'Лучшая RPG с глубоким сюжетом и отличной оптимизацией на ПК.');
INSERT INTO reviews (game_id, user_id, score, comment) VALUES (1, 2, 9, 'Отличная графика и атмосфера, после патчей работает стабильно.');