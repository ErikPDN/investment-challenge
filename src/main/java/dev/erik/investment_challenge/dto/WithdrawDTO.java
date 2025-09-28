package dev.erik.investment_challenge.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record WithdrawDTO(@NotNull @PastOrPresent LocalDate withdrawalDate) {
}
