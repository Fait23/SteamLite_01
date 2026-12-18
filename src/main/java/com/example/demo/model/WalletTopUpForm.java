package com.example.demo.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public class WalletTopUpForm {
    @NotNull(message = "Укажите сумму пополнения")
    @DecimalMin(value = "1.00", message = "Минимальная сумма — $1")
    @DecimalMax(value = "500.00", message = "Максимальная сумма — $500")
    @Digits(integer = 3, fraction = 2, message = "Укажите не более двух знаков после запятой")
    private BigDecimal amount;

    @Pattern(regexp = "CARD|PROMO", message = "Выберите доступный способ пополнения")
    private String paymentMethod = "CARD";

    @Pattern(regexp = "^$|^[0-9]{4}$", message = "Укажите последние 4 цифры карты")
    private String cardLastFour;

    private String promoCode;

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getCardLastFour() { return cardLastFour; }
    public void setCardLastFour(String cardLastFour) { this.cardLastFour = cardLastFour; }
    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }
}