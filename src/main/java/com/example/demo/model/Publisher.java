package com.example.demo.model;

public class Publisher extends BaseEntity {
    private String name;
    private String country;
    private Integer foundedYear;

    public Publisher() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public Integer getFoundedYear() { return foundedYear; }
    public void setFoundedYear(Integer foundedYear) { this.foundedYear = foundedYear; }

    @Override
    public String toString() {
        return "Publisher{id=" + id + ", name='" + name + "', country='" + country + "'}";
    }
}