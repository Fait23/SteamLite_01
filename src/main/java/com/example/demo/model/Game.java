package com.example.demo.model;

public class Game extends BaseEntity {
    private int publisherId;
    private String publisherName;
    private String platform;
    private String title;
    private double price;
    private double rating;
    private String category;
    private String status;

    private Integer ramGb;
    private Double storageGb;
    private String consoleType;
    private Boolean isPhysicalDisc;
    private Boolean hasIap;
    private Double downloadSizeMb;

    public Game() {
    }


    public double getDeveloperRevenue() {
        double feeRate = "PC".equalsIgnoreCase(platform) ? 0.30 : 0.15;
        return Math.round(price * (1.0 - feeRate) * 100.0) / 100.0;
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

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getRamGb() { return ramGb; }
    public void setRamGb(Integer ramGb) { this.ramGb = ramGb; }

    public Double getStorageGb() { return storageGb; }
    public void setStorageGb(Double storageGb) { this.storageGb = storageGb; }

    public String getConsoleType() { return consoleType; }
    public void setConsoleType(String consoleType) { this.consoleType = consoleType; }

    public Boolean getIsPhysicalDisc() { return isPhysicalDisc; }
    public void setIsPhysicalDisc(Boolean isPhysicalDisc) { this.isPhysicalDisc = isPhysicalDisc; }

    public Boolean getHasIap() { return hasIap; }
    public void setHasIap(Boolean hasIap) { this.hasIap = hasIap; }

    public Double getDownloadSizeMb() { return downloadSizeMb; }
    public void setDownloadSizeMb(Double downloadSizeMb) { this.downloadSizeMb = downloadSizeMb; }

    @Override
    public String toString() {
        return "Game{id=" + id + ", title='" + title + "', platform='" + platform + "', price=" + price + "}";
    }
}