package com.example.demo.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReviewForm {
    @Min(value = 1, message = "Минимальная оценка — 1 звезда")
    @Max(value = 5, message = "Максимальная оценка — 5 звёзд")
    private int score = 5;

    @NotBlank(message = "Напишите текст отзыва")
    @Size(max = 500, message = "Отзыв не должен превышать 500 символов")
    private String comment;

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}