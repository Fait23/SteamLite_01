
INSERT INTO publishers (name, country, founded_year) VALUES ('CD Projekt Red', 'Poland', 2002) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Valve Corporation', 'USA', 1996) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Sony Interactive', 'Japan', 1993) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Microsoft Xbox Studios', 'USA', 2000) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('HoYoverse', 'Singapore', 2012) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Rockstar Games', 'USA', 1998) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('FromSoftware', 'Japan', 1986) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Supergiant Games', 'USA', 2009) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Larian Studios', 'Belgium', 1996) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('ConcernedApe', 'USA', 2012) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Re-Logic', 'USA', 2011) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Team Cherry', 'Australia', 2014) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Behaviour Interactive', 'Canada', 1992) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('CAPCOM Co., Ltd.', 'Japan', 1979) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Bethesda Softworks', 'USA', 1986) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('2K', 'USA', 2005) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Paradox Interactive', 'Sweden', 1999) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Electronic Arts', 'USA', 1982) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Digital Extremes', 'Canada', 1993) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('KRAFTON, Inc.', 'South Korea', 2007) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('SCS Software', 'Czech Republic', 1997) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('ZA/UM', 'Estonia', 2016) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Mega Crit', 'USA', 2015) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Studio MDHR', 'Canada', 2013) ON CONFLICT DO NOTHING;
INSERT INTO publishers (name, country, founded_year) VALUES ('Activision', 'USA', 1979) ON CONFLICT DO NOTHING;


INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'CD Projekt Red'), 'PC', 'Cyberpunk 2077', 59.99, 50, 9.1, 'RPG', 'APPROVED', 2020,
        'Открытый мир мегаполиса Найт-Сити, где власть, роскошь и модификации тела ценятся выше всего. Станьте киберпанком и создайте свою легенду.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1091500/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/ss_2f649b68d579bf87011487d29bc4ccbfdd97d34f.1920x1080.jpg?t=1794474878',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1091500/900f9bda156599fcd235f08ffb64667f9baa1afe/ss_900f9bda156599fcd235f08ffb64667f9baa1afe.1920x1080.jpg?t=1794474878',
        16, 70.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'CD Projekt Red'), 'PC', 'The Witcher 3: Wild Hunt', 39.99, 75, 9.9, 'RPG', 'APPROVED', 2015,
        'Вы — Геральт из Ривии, наёмный охотник на чудовищ. В вашем распоряжении целый континент, разоренный войной и кишащий монстрами.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/292030/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/292030/f7f564ecedd09b3e503b071a637aeefdedbeedd8/ss_f7f564ecedd09b3e503b071a637aeefdedbeedd8.1920x1080.jpg?t=1797005586',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/292030/0a38e4d0d57f15934772dbe09b322d08132d5518/ss_0a38e4d0d57f15934772dbe09b322d08132d5518.1920x1080.jpg?t=1797005586',
        8, 50.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'FromSoftware'), 'PC', 'Elden Ring', 59.99, 30, 9.7, 'RPG', 'APPROVED', 2022,
        'Восстань, Погасший! Междуземье ждёт своего нового повелителя. Огромный бесшовный мир тёмного фэнтези от Хидэтаки Миядзаки и Джорджа Мартина.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1245620/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/ss_943bf6fe62352757d9070c1d33e50b92fe8539f1.1920x1080.jpg?t=1790290043',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1245620/ss_dcdac9e4b26ac0ee5248bfd2967d764fd00cdb42.1920x1080.jpg?t=1790290043',
        12, 60.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Rockstar Games'), 'PC', 'Red Dead Redemption 2', 59.99, 60, 9.8, 'Action', 'APPROVED', 2019,
        'Америка, 1899 год. Эпоха Дикого Запада подходит к концу. Артур Морган и банда Ван дер Линде вынуждены пуститься в бега через всю страну.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1174180/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1174180/ss_66b553f4c209476d3e4ce25fa4714002cc914c4f.1920x1080.jpg?t=1759502961',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1174180/ss_bac60bacbf5da8945103648c08d27d5e202444ca.1920x1080.jpg?t=1759502961',
        12, 120.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Valve Corporation'), 'PC', 'Counter-Strike 2', 0.0, 0, 9.0, 'Action', 'APPROVED', 2023,
        'Крупнейший технологический скачок в истории Counter-Strike на движке Source 2: динамический дым, обновленные карты и соревновательный рейтинг.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/730/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/730/9c8b8fd6ebb2c84a1c38541369e6c05db7f1fbe0/ss_9c8b8fd6ebb2c84a1c38541369e6c05db7f1fbe0.1920x1080.jpg?t=1793054556',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/730/4ef95eed5fcd98c576bf13e024bc6c845b622132/ss_4ef95eed5fcd98c576bf13e024bc6c845b622132.1920x1080.jpg?t=1793054556',
        8, 85.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Valve Corporation'), 'PC', 'Dota 2', 0.0, 0, 8.9, 'MOBA', 'APPROVED', 2013,
        'Ежедневно миллионы игроков по всему миру сражаются от лица одного из более чем ста героев. Глубочайшая командная стратегия в реальном времени.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/570/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/570/ss_ad8eee787704745ccdecdfde3a5cd2733704898d.1920x1080.jpg?t=1796860592',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/570/ss_7ab506679d42bfc0c0e40639887176494e0466d9.1920x1080.jpg?t=1796860592',
        4, 60.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Supergiant Games'), 'PC', 'Hades II', 29.99, 15, 9.6, 'Action', 'APPROVED', 2024,
        'Сразитесь за пределами Подземного мира, используя тёмную магию, чтобы одолеть Титана Времени в продолжении культового roguelike.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1145350/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145350/ss_ef0f63061d0a0a9a7e46f3b84f125d25330e8f19.1920x1080.jpg?t=1779901265',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1145350/ss_f28befd916e59b8bf0a8a801b8a498b8adaa01eb.1920x1080.jpg?t=1779901265',
        8, 10.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Sony Interactive'), 'CONSOLE', 'God of War Ragnarök', 69.99, 20, 9.8, 'Action', 'APPROVED', 2024,
        'Кратос и Атрей должны отправиться в каждый из Девяти миров в поисках ответов, пока силы Асгарда готовятся к предсказанной битве.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/2322010/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2322010/ss_7c59382e67eadf779e0e15c3837ee91158237f11.1920x1080.jpg?t=1776465233',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2322010/ss_05f27139b15c5410d07cd59b7b52adbdf73e13da.1920x1080.jpg?t=1776465233',
        NULL, NULL, 'PS5', TRUE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Sony Interactive'), 'CONSOLE', 'Ghost of Tsushima', 59.99, 25, 9.5, 'Action', 'APPROVED', 2024,
        'Конец XIII века. Монгольская империя разоряет целые народы. Самурай Дзин Сакай готов на всё, чтобы защитить свой народ и освободить остров Цусима.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/2215430/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2215430/ss_51eb1a47a41271abb0aa781de576f704d95b601b.1920x1080.jpg?t=1763409398',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2215430/ss_d60e16422fc1605181e0fedee3e2cfc1e02c750e.1920x1080.jpg?t=1763409398',
        NULL, NULL, 'PS5', TRUE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Microsoft Xbox Studios'), 'CONSOLE', 'Forza Horizon 5', 59.99, 50, 9.2, 'Sports', 'APPROVED', 2021,
        'Вас ждёт бесконечный калейдоскоп приключений Horizon! Совершайте захватывающие поездки по ярким и постоянно меняющимся пейзажам Мексики.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1551360/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1551360/ss_cf56e25a0290556ba83229eb0ab370d10be0407c.1920x1080.jpg?t=1788546569',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1551360/ss_00f0090174380eeaf8753bd3d1028b6772c3aebf.1920x1080.jpg?t=1788546569',
        NULL, NULL, 'Xbox Series X', FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Microsoft Xbox Studios'), 'CONSOLE', 'Halo Infinite', 49.99, 40, 8.7, 'Action', 'APPROVED', 2021,
        'Когда вся надежда потеряна и судьба человечества висит на волоске, Мастер Чиф готов сразиться с самым безжалостным врагом.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1240440/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1240440/8f26ccb1035f6244fa8207a95435666d57e9c77f/ss_8f26ccb1035f6244fa8207a95435666d57e9c77f.1920x1080.jpg?t=1774464322',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/1240440/11b6e12f4fe97f00ef37d4d9c7b730bfd5d07fdd/ss_11b6e12f4fe97f00ef37d4d9c7b730bfd5d07fdd.1920x1080.jpg?t=1774464322',
        NULL, NULL, 'Xbox Series X', FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Sony Interactive'), 'CONSOLE', 'EA SPORTS FC 25', 69.99, 35, 7.8, 'Sports', 'APPROVED', 2024,
        'Новые способы побеждать за клуб: режим 5 на 5 Rush, обновлённая тактическая система FC IQ и полная аутентичность мировых лиг.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/2669320/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2669320/ss_857b4aaf3c10b2a886d60f029f32b2f86d968311.1920x1080.jpg?t=1788548615',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/2669320/ss_aeeea35bf96fad387b97befd9a5c4b9d8ee2ac1a.1920x1080.jpg?t=1788548615',
        NULL, NULL, 'PS5', TRUE, TRUE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'HoYoverse'), 'MOBILE', 'Genshin Impact', 0.0, 0, 9.1, 'RPG', 'APPROVED', 2020,
        'Отправляйтесь в путешествие по волшебному миру Тейват, раскройте тайны стихий и найдите потерянного близнеца.',
        '/images/screenshot-placeholder.svg',
        'https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=600&q=80',
        'https://images.unsplash.com/photo-1511512578047-dfb367046420?w=600&q=80',
        NULL, NULL, NULL, FALSE, TRUE, 3500.0) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'HoYoverse'), 'MOBILE', 'Honkai: Star Rail', 0.0, 0, 9.3, 'RPG', 'APPROVED', 2023,
        'Космическая фэнтези-RPG от HoYoverse: садитесь на Звёздный экспресс и исследуйте бесконечные миры галактики.',
        '/images/screenshot-placeholder.svg',
        'https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600&q=80',
        'https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=600&q=80',
        NULL, NULL, NULL, FALSE, TRUE, 2800.0) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'HoYoverse'), 'MOBILE', 'Zenless Zone Zero', 0.0, 0, 8.8, 'Action', 'APPROVED', 2024,
        'Динамичный городской фэнтези-экшен в мегаполисе Нью-Эриду. Соберите отряд агентов и покорите опасные каверны.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/4162040/header.jpg',
        'https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=600&q=80',
        'https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=600&q=80',
        NULL, NULL, NULL, FALSE, TRUE, 3100.0) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Valve Corporation'), 'PC', 'Portal 2', 9.99, 80, 9.9, 'Puzzle', 'APPROVED', 2011,
        'Легендарная физическая головоломка от первого лица с кооперативным режимом и неповторимым юмором GLaDOS.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/620/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/620/ss_f3f6787d74739d3b2ec8a484b5c994b3d31ef325.1920x1080.jpg?t=1790187113',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/620/ss_6a4f5afdaa98402de9cf0b59fed27bab3256a6f4.1920x1080.jpg?t=1790187113',
        2, 8.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Valve Corporation'), 'PC', 'Half-Life: Alyx (Beta)', 59.99, 0, 9.4, 'Action', 'PENDING', 2026,
        'Новая глава во вселенной Half-Life, ожидающая финального одобрения модерации магазина.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/546560/header.jpg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/546560/ss_d61365e93f20ceb5a94a1e5b2811cf504cbfa303.1920x1080.jpg?t=1790202165',
        NULL, 12, 67.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Rockstar Games'), 'PC', 'GTA VI: Vice City Preview', 79.99, 0, 9.5, 'Action', 'PENDING', 2026,
        'Предварительная страница игры в базе данных — ожидает подтверждения даты релиза администратором.',
        '/images/screenshot-placeholder.svg',
        'https://shared.akamai.steamstatic.com/store_item_assets/steam/apps/271590/ss_32aa18ab3175e3002217862dd5917646d298ab6b.1920x1080.jpg?t=1765387725',
        NULL, 16, 150.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Larian Studios'), 'PC', 'Baldur''s Gate 3', 59.99, 0, 9.7, 'RPG', 'APPROVED', 2023,
        'Соберите отряд, создайте героя и отправьтесь в кинематографическое приключение по Забытым Королевствам, где решения меняют ход истории.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1086940/header.jpg', NULL, NULL, 8, 150.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'ConcernedApe'), 'PC', 'Stardew Valley', 14.99, 0, 9.6, 'Simulation', 'APPROVED', 2016,
        'Начните новую жизнь в долине: выращивайте урожай, знакомьтесь с соседями, исследуйте пещеры и восстановите старую ферму.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/413150/header.jpg', NULL, NULL, 2, 0.5, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Re-Logic'), 'PC', 'Terraria', 9.99, 0, 9.4, 'Indie', 'APPROVED', 2011,
        'Копайте, сражайтесь, исследуйте и стройте в огромном процедурном мире, полном редких сокровищ и опасных противников.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/105600/header.jpg', NULL, NULL, 2, 0.5, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Team Cherry'), 'PC', 'Hollow Knight', 14.99, 0, 9.5, 'Adventure', 'APPROVED', 2017,
        'Исследуйте древнее королевство насекомых, сражайтесь с его обитателями и раскрывайте тайны подземного Халлоунеста.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/367520/header.jpg', NULL, NULL, 4, 9.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Behaviour Interactive'), 'PC', 'Dead by Daylight', 19.99, 0, 8.7, 'Horror', 'APPROVED', 2016,
        'Асимметричный сетевой хоррор: четверо выживших пытаются сбежать от неумолимого убийцы в меняющихся испытаниях.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/381210/header.jpg', NULL, NULL, 8, 50.0, NULL, FALSE, TRUE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'CAPCOM Co., Ltd.'), 'PC', 'Resident Evil 4', 39.99, 0, 9.3, 'Horror', 'APPROVED', 2023,
        'Леон Кеннеди отправляется в отдалённую европейскую деревню, чтобы спасти похищенную дочь президента от неизвестной угрозы.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/2050650/header.jpg', NULL, NULL, 8, 60.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Bethesda Softworks'), 'PC', 'DOOM Eternal', 39.99, 0, 9.2, 'Shooter', 'APPROVED', 2020,
        'Станьте Палачом Рока и прорубите путь сквозь демонические орды в стремительном шутере с мощным арсеналом.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/782330/header.jpg', NULL, NULL, 8, 80.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Sony Interactive'), 'PC', 'HELLDIVERS 2', 39.99, 0, 9.0, 'Shooter', 'APPROVED', 2024,
        'Вступите в элитный отряд Адской Десантуры и защищайте Супер-Землю в кооперативных боях против инопланетных угроз.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/553850/header.jpg', NULL, NULL, 8, 100.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = '2K'), 'PC', 'Sid Meier''s Civilization VI', 59.99, 0, 9.1, 'Strategy', 'APPROVED', 2016,
        'Постройте империю, которая выдержит испытание временем: развивайте города, исследуйте технологии и соперничайте с лидерами мира.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/289070/header.jpg', NULL, NULL, 4, 17.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Microsoft Xbox Studios'), 'PC', 'Age of Empires II: Definitive Edition', 19.99, 0, 9.3, 'Strategy', 'APPROVED', 2019,
        'Управляйте одной из исторических цивилизаций, собирайте ресурсы и ведите армии к победе в обновлённой классике стратегии в реальном времени.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/813780/header.jpg', NULL, NULL, 4, 30.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Paradox Interactive'), 'PC', 'Cities: Skylines', 29.99, 0, 9.0, 'Simulation', 'APPROVED', 2015,
        'Спроектируйте город с нуля: прокладывайте дороги, развивайте районы и балансируйте бюджет, транспорт и потребности жителей.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/255710/header.jpg', NULL, NULL, 4, 4.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Electronic Arts'), 'PC', 'The Sims 4', 0.00, 0, 8.5, 'Simulation', 'APPROVED', 2014,
        'Создавайте персонажей, стройте дома и направляйте истории симов в бесплатном симуляторе жизни с обширными возможностями творчества.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1222670/header.jpg', NULL, NULL, 4, 26.0, NULL, FALSE, TRUE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Digital Extremes'), 'PC', 'Warframe', 0.00, 0, 9.0, 'Action', 'APPROVED', 2013,
        'Станьте Тэнно — воином в биомеханической броне — и объединяйтесь с другими игроками в стремительных научно-фантастических миссиях.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/230410/header.jpg', NULL, NULL, 4, 50.0, NULL, FALSE, TRUE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Electronic Arts'), 'PC', 'Apex Legends', 0.00, 0, 8.8, 'Shooter', 'APPROVED', 2019,
        'Выберите легенду с уникальными умениями и сражайтесь в отряде за первенство в динамичной бесплатной королевской битве.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1172470/header.jpg', NULL, NULL, 6, 75.0, NULL, FALSE, TRUE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'KRAFTON, Inc.'), 'PC', 'PUBG: BATTLEGROUNDS', 0.00, 0, 8.6, 'Shooter', 'APPROVED', 2017,
        'Высаживайтесь на остров, ищите снаряжение и переживите соперников в тактической королевской битве, ставшей бесплатной.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/578080/header.jpg', NULL, NULL, 8, 40.0, NULL, FALSE, TRUE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Valve Corporation'), 'PC', 'Team Fortress 2', 0.00, 0, 9.1, 'Shooter', 'APPROVED', 2007,
        'Выберите один из девяти классов и участвуйте в командных матчах с узнаваемым юмором, картами и постоянными событиями.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/440/header.jpg', NULL, NULL, 2, 15.0, NULL, FALSE, TRUE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'SCS Software'), 'PC', 'Euro Truck Simulator 2', 19.99, 0, 9.2, 'Racing', 'APPROVED', 2012,
        'Ведите грузовики по дорогам Европы, выполняйте заказы и развивайте собственную транспортную компанию.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/227300/header.jpg', NULL, NULL, 4, 25.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Microsoft Xbox Studios'), 'PC', 'Forza Horizon 4', 59.99, 0, 9.1, 'Racing', 'APPROVED', 2018,
        'Исследуйте открытый мир Великобритании, собирайте автомобили и участвуйте в гонках, меняющихся вместе с временами года.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1293830/header.jpg', NULL, NULL, 8, 80.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Electronic Arts'), 'PC', 'It Takes Two', 39.99, 0, 9.4, 'Adventure', 'APPROVED', 2021,
        'Пройдите необычное кооперативное приключение вдвоём: каждая глава предлагает новые способности, испытания и способы взаимодействия.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/1426210/header.jpg', NULL, NULL, 8, 50.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'ZA/UM'), 'PC', 'Disco Elysium - The Final Cut', 39.99, 0, 9.2, 'RPG', 'APPROVED', 2019,
        'Расследуйте убийство в разорённом городе, выбирая навыки, реплики и поступки детектива в необычной ролевой истории.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/632470/header.jpg', NULL, NULL, 4, 20.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Mega Crit'), 'PC', 'Slay the Spire', 24.99, 0, 9.4, 'Strategy', 'APPROVED', 2019,
        'Соберите уникальную колоду и поднимайтесь по меняющейся башне, сочетая карты, реликвии и тактические решения в каждом забеге.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/646570/header.jpg', NULL, NULL, 2, 1.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Studio MDHR'), 'PC', 'Cuphead', 19.99, 0, 9.3, 'Indie', 'APPROVED', 2017,
        'Сражайтесь с необычными боссами в сложном run-and-gun приключении, нарисованном в стиле классической анимации 1930-х годов.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/268910/header.jpg', NULL, NULL, 3, 4.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Activision'), 'PC', 'Sekiro: Shadows Die Twice', 59.99, 0, 9.4, 'Action', 'APPROVED', 2019,
        'Станьте одноруким синоби и спасите молодого господина, используя точное фехтование, скрытность и крюк-кошку в феодальной Японии.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/814380/header.jpg', NULL, NULL, 8, 25.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;

INSERT INTO games (publisher_id, platform, title, price, discount_percent, rating, category, status, release_year, description, cover_url, screenshot_1, screenshot_2, ram_gb, storage_gb, console_type, is_physical_disc, has_iap, download_size_mb)
VALUES ((SELECT id FROM publishers WHERE name = 'Bethesda Softworks'), 'PC', 'The Elder Scrolls V: Skyrim Special Edition', 39.99, 0, 9.2, 'RPG', 'APPROVED', 2016,
        'Исследуйте северную провинцию Тамриэля, выполняйте задания и раскройте силу драконорождённого в масштабной фэнтезийной RPG.',
        'https://cdn.cloudflare.steamstatic.com/steam/apps/489830/header.jpg', NULL, NULL, 8, 12.0, NULL, FALSE, FALSE, NULL) ON CONFLICT DO NOTHING;


INSERT INTO users (username, email, password_hash, balance, role) VALUES ('daniar_dev', 'daniar@alatoo.edu.kg', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 250.00, 'USER') ON CONFLICT DO NOTHING;
INSERT INTO users (username, email, password_hash, balance, role) VALUES ('alex_gamer', 'alex@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 85.00, 'USER') ON CONFLICT DO NOTHING;
INSERT INTO users (username, email, password_hash, balance, role) VALUES ('admin', 'admin@steamlite.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 500.00, 'ADMIN') ON CONFLICT DO NOTHING;
INSERT INTO users (username, email, password_hash, balance, role) VALUES ('pixel_anna', 'anna.review@steamlite.invalid', 'seed-disabled', 0.00, 'USER') ON CONFLICT DO NOTHING;
INSERT INTO users (username, email, password_hash, balance, role) VALUES ('oleg_play', 'oleg.review@steamlite.invalid', 'seed-disabled', 0.00, 'USER') ON CONFLICT DO NOTHING;

INSERT INTO user_library (user_id, game_id, purchase_price)
SELECT u.id, g.id, 10.00 FROM users u CROSS JOIN games g
WHERE u.email = 'daniar@alatoo.edu.kg' AND g.title = 'The Witcher 3: Wild Hunt'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-relationships')
ON CONFLICT DO NOTHING;
INSERT INTO user_library (user_id, game_id, purchase_price)
SELECT u.id, g.id, 0.00 FROM users u CROSS JOIN games g
WHERE u.email = 'daniar@alatoo.edu.kg' AND g.title = 'Dota 2'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-relationships')
ON CONFLICT DO NOTHING;
INSERT INTO user_library (user_id, game_id, purchase_price)
SELECT u.id, g.id, 30.00 FROM users u CROSS JOIN games g
WHERE u.email = 'alex@example.com' AND g.title = 'Cyberpunk 2077'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-relationships')
ON CONFLICT DO NOTHING;

INSERT INTO wishlist (user_id, game_id)
SELECT u.id, g.id FROM users u CROSS JOIN games g
WHERE u.email = 'daniar@alatoo.edu.kg' AND g.title = 'Elden Ring'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-relationships')
ON CONFLICT DO NOTHING;
INSERT INTO wishlist (user_id, game_id)
SELECT u.id, g.id FROM users u CROSS JOIN games g
WHERE u.email = 'daniar@alatoo.edu.kg' AND g.title = 'God of War Ragnarök'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-relationships')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment)
SELECT g.id, u.id, 10, 'Эталонная RPG: проработанный мир, квесты и атмосфера на 10 из 10.'
FROM games g CROSS JOIN users u
WHERE g.title = 'The Witcher 3: Wild Hunt' AND u.email = 'daniar@alatoo.edu.kg'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-relationships')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment)
SELECT g.id, u.id, 9, 'После обновлений Найт-Сити ощущается невероятно живым, трассировка лучей топ.'
FROM games g CROSS JOIN users u
WHERE g.title = 'Cyberpunk 2077' AND u.email = 'alex@example.com'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-relationships')
ON CONFLICT DO NOTHING;

INSERT INTO seed_markers (marker_key) VALUES ('demo-relationships') ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Найт-Сити цепляет атмосферой: побочные истории легко затягивают на весь вечер.', TIMESTAMP '2025-02-14 19:25:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Cyberpunk 2077' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'После обновлений играть стало заметно приятнее, а город хочется изучать без спешки.', TIMESTAMP '2025-07-03 21:10:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Cyberpunk 2077' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Истории и персонажи до сих пор впечатляют, а дополнение отлично расширяет приключение.', TIMESTAMP '2025-01-21 17:40:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'The Witcher 3: Wild Hunt' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Мир огромный, задания запоминаются, хотя некоторые поездки между точками затягиваются.', TIMESTAMP '2025-09-11 20:05:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'The Witcher 3: Wild Hunt' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Исследование Междуземья постоянно награждает любопытство, а боссы требуют настоящей выдержки.', TIMESTAMP '2025-03-08 16:15:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Elden Ring' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 6, 'Очень красивое и сложное приключение, но без подсказок легко надолго застрять.', TIMESTAMP '2025-11-19 22:30:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Elden Ring' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Потрясающее путешествие с сильной историей и невероятно живым миром.', TIMESTAMP '2025-04-02 18:20:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Red Dead Redemption 2' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Темп неторопливый, зато случайные встречи и детали мира постоянно удивляют.', TIMESTAMP '2025-10-07 19:45:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Red Dead Redemption 2' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Матчи ощущаются динамично, а обновлённая стрельба добавила знакомым картам свежести.', TIMESTAMP '2025-05-16 20:00:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Counter-Strike 2' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 6, 'Играю с друзьями по вечерам, но иногда подбор соперников бывает утомительным.', TIMESTAMP '2025-12-01 21:35:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Counter-Strike 2' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Каждый матч складывается по-новому, а героев хватает на сотни часов экспериментов.', TIMESTAMP '2025-06-05 18:55:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Dota 2' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 6, 'Глубокая командная игра, но новичкам понадобится время, чтобы освоиться.', TIMESTAMP '2025-12-12 22:10:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Dota 2' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Музыка, быстрые бои и выразительные персонажи делают каждый забег особенным.', TIMESTAMP '2025-08-22 17:30:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Hades II' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Очень затягивает собирать новые сочетания оружия, хотя отдельные попытки похожи друг на друга.', TIMESTAMP '2025-12-15 19:15:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Hades II' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Постановка и отношения Кратоса с Атреем цепляют сильнее любых эффектных битв.', TIMESTAMP '2025-02-28 20:25:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'God of War Ragnarök' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Красивая большая история, а побочные задания иногда оказываются не хуже основных.', TIMESTAMP '2025-10-18 18:05:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'God of War Ragnarök' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Остров хочется фотографировать на каждом повороте, а дуэли поставлены великолепно.', TIMESTAMP '2025-03-19 16:50:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Ghost of Tsushima' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Боевая система радует, а смена стиля исследования делает открытый мир менее однообразным.', TIMESTAMP '2025-11-06 20:40:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Ghost of Tsushima' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Поездки по Мексике дарят отличный маршрут и ощущение праздника даже после многих гонок.', TIMESTAMP '2025-04-27 17:15:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Forza Horizon 5' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Большой выбор машин и событий, иногда только меню и награды перегружены.', TIMESTAMP '2025-09-29 21:00:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Forza Horizon 5' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Перестрелки бодрые, а исследовать кольцо интереснее, чем ожидала от шутера.', TIMESTAMP '2025-06-24 19:35:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Halo Infinite' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 6, 'Стрельба приятная, но хотелось бы больше разнообразных сюжетных миссий.', TIMESTAMP '2025-12-08 20:20:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Halo Infinite' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Тактическая система стала глубже, а матчи с друзьями по-прежнему отлично работают.', TIMESTAMP '2025-07-13 18:45:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'EA SPORTS FC 25' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 6, 'Поиграть с компанией весело, но баланс и часть режимов всё ещё требуют доработки.', TIMESTAMP '2025-11-28 21:55:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'EA SPORTS FC 25' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Тейват приятно исследовать без спешки, а музыка и задания регионов запоминаются надолго.', TIMESTAMP '2025-08-03 16:30:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Genshin Impact' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Много хороших персонажей и событий, но для полного прохождения нужно немало времени.', TIMESTAMP '2025-12-03 18:10:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Genshin Impact' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 10, 'Пошаговые бои бодрые, а новые локации и персонажи постоянно меняют настроение команды.', TIMESTAMP '2025-09-04 17:05:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Honkai: Star Rail' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 6, 'История и постановка нравятся, но ежедневные активности быстро становятся привычной рутиной.', TIMESTAMP '2025-12-16 20:30:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Honkai: Star Rail' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 8, 'Бои выглядят эффектно, а персонажи быстро раскрываются, особенно в командных испытаниях.', TIMESTAMP '2025-10-14 18:25:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Zenless Zone Zero' AND u.email = 'anna.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;
INSERT INTO reviews (game_id, user_id, score, comment, created_at)
SELECT g.id, u.id, 6, 'Стиль и музыка отличные, но хотелось бы больше разнообразия в активностях между боями.', TIMESTAMP '2025-12-18 17:50:00'
FROM games g CROSS JOIN users u
WHERE g.title = 'Zenless Zone Zero' AND u.email = 'oleg.review@steamlite.invalid'
  AND NOT EXISTS (SELECT 1 FROM seed_markers WHERE marker_key = 'demo-game-reviews-v1')
ON CONFLICT DO NOTHING;

INSERT INTO seed_markers (marker_key) VALUES ('demo-game-reviews-v1') ON CONFLICT DO NOTHING;
