DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS user_library;
DROP TABLE IF EXISTS games;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS publishers;

CREATE TABLE publishers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    country VARCHAR(60) NOT NULL,
    founded_year INT
);


CREATE TABLE games (
    id INT AUTO_INCREMENT PRIMARY KEY,
    publisher_id INT NOT NULL,
    platform VARCHAR(20) NOT NULL,
    title VARCHAR(100) NOT NULL,
    price DOUBLE NOT NULL CHECK (price >= 0),
    rating DOUBLE NOT NULL CHECK (rating >= 0 AND rating <= 10),
    category VARCHAR(50),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    ram_gb INT,
    storage_gb DOUBLE,
    console_type VARCHAR(50),
    is_physical_disc BOOLEAN,
    has_iap BOOLEAN,
    download_size_mb DOUBLE,
    CONSTRAINT fk_game_publisher FOREIGN KEY (publisher_id) REFERENCES publishers(id) ON DELETE CASCADE
);


CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    balance DOUBLE NOT NULL DEFAULT 0.0 CHECK (balance >= 0),
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER'
);


CREATE TABLE user_library (
    user_id INT NOT NULL,
    game_id INT NOT NULL,
    purchase_price DOUBLE NOT NULL,
    purchased_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, game_id),
    CONSTRAINT fk_lib_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_lib_game FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE
);


CREATE TABLE reviews (
    id INT AUTO_INCREMENT PRIMARY KEY,
    game_id INT NOT NULL,
    user_id INT NOT NULL,
    score INT NOT NULL CHECK (score >= 1 AND score <= 10),
    comment VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_user_game_review UNIQUE (user_id, game_id),
    CONSTRAINT fk_rev_game FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    CONSTRAINT fk_rev_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);