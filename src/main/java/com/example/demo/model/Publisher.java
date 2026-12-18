package com.example.demo.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class Publisher extends BaseEntity {
    @NotBlank(message = "Название издателя обязательно")
    @Size(max = 100, message = "Название издателя не должно превышать 100 символов")
    private String name;
    @NotBlank(message = "Страна издателя обязательна")
    @Size(max = 60, message = "Название страны не должно превышать 60 символов")
    private String country;
    @Min(value = 1800, message = "Год основания должен быть не раньше 1800")
    @Max(value = 2100, message = "Проверьте год основания")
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