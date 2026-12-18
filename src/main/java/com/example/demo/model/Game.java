package com.example.demo.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class Game extends BaseEntity {
    @Min(value = 1, message = "Выберите издателя игры")
    private int publisherId;
    private String publisherName;
    @NotBlank(message = "Укажите платформу")
    @Pattern(regexp = "PC|CONSOLE|MOBILE", message = "Выберите одну из доступных платформ")
    @Size(max = 20, message = "Название платформы слишком длинное")
    private String platform;
    @NotBlank(message = "Название игры обязательно")
    @Size(max = 100, message = "Название игры не должно превышать 100 символов")
    private String title;
    @DecimalMin(value = "0.00", message = "Цена не может быть отрицательной")
    @DecimalMax(value = "100000.00", message = "Цена слишком велика")
    private double price;
    @Min(value = 0, message = "Скидка не может быть отрицательной")
    @Max(value = 95, message = "Максимальная скидка — 95%")
    private int discountPercent;
    @DecimalMin(value = "0.0", message = "Рейтинг должен быть не меньше 0")
    @DecimalMax(value = "10.0", message = "Рейтинг не может превышать 10")
    private double rating;
    @Size(max = 50, message = "Жанр слишком длинный")
    private String category;
    @Pattern(regexp = "APPROVED|PENDING", message = "Выберите корректный статус")
    private String status;
    @Min(value = 1970, message = "Год релиза должен быть не раньше 1970")
    @Max(value = 2100, message = "Проверьте год релиза")
    private Integer releaseYear;
    @Size(max = 1000, message = "Описание не должно превышать 1000 символов")
    private String description;
    @Size(max = 500, message = "Ссылка на обложку слишком длинная")
    private String coverUrl;
    @Size(max = 500, message = "Ссылка на скриншот слишком длинная")
    private String screenshot1;
    @Size(max = 500, message = "Ссылка на скриншот слишком длинная")
    private String screenshot2;

    @Min(value = 1, message = "Оперативная память должна быть положительным числом")
    private Integer ramGb;
    @DecimalMin(value = "0.1", message = "Объём диска должен быть положительным числом")
    private Double storageGb;
    @Size(max = 50, message = "Название консоли слишком длинное")
    private String consoleType;
    private Boolean isPhysicalDisc;
    private Boolean hasIap;
    @DecimalMin(value = "0.1", message = "Размер загрузки должен быть положительным числом")
    private Double downloadSizeMb;

    public Game() {
    }

    public double getFinalPrice() {
        if (price <= 0 || discountPercent <= 0) {
            return Math.round(price * 100.0) / 100.0;
        }
        double discounted = price * (1.0 - discountPercent / 100.0);
        return Math.round(discounted * 100.0) / 100.0;
    }

    public String getSafeCoverUrl() {
        if (coverUrl != null && !coverUrl.isBlank()) {
            return coverUrl;
        }
        return "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=600&q=80";
    }

    public double getDeveloperRevenue() {
        double feeRate = "PC".equalsIgnoreCase(platform) ? 0.30 : 0.15;
        return Math.round(getFinalPrice() * (1.0 - feeRate) * 100.0) / 100.0;
    }

    public int getPublisherId() { return publisherId; }
    public void setPublisherId(int publisherId) { this.publisherId = publisherId; }

    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(int discountPercent) { this.discountPercent = discountPercent; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getReleaseYear() { return releaseYear; }
    public void setReleaseYear(Integer releaseYear) { this.releaseYear = releaseYear; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public String getScreenshot1() { return screenshot1; }
    public void setScreenshot1(String screenshot1) { this.screenshot1 = screenshot1; }

    public String getScreenshot2() { return screenshot2; }
    public void setScreenshot2(String screenshot2) { this.screenshot2 = screenshot2; }

    public Integer getRamGb() { return ramGb; }
    public void setRamGb(Integer ramGb) { this.ramGb = ramGb; }

    public Double getStorageGb() { return storageGb; }
    public void setStorageGb(Double storageGb) { this.storageGb = storageGb; }

    public String getConsoleType() { return consoleType; }
    public void setConsoleType(String consoleType) { this.consoleType = consoleType; }

    public Boolean getIsPhysicalDisc() { return isPhysicalDisc; }
    public void setIsPhysicalDisc(Boolean isPhysicalDisc) { this.isPhysicalDisc = isPhysicalDisc; }

    public Boolean getHasIap() { return hasIap; }
    public void setHasIap(Boolean hasIap) { this.hasIap = hasIap; }public Double getDownloadSizeMb() { return downloadSizeMb; }
    public void setDownloadSizeMb(Double downloadSizeMb) { this.downloadSizeMb = downloadSizeMb; }
}