package dev.erik.investment_challenge.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

public record InvestmentCreateDTO(@NotBlank String owner, @NotNull @Positive BigDecimal initialAmount,
    @NotNull @PastOrPresent LocalDate creationDate) {
}
