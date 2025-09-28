package dev.erik.investment_challenge.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvestmentViewDTO(
    Long id,
    String owner,
    BigDecimal initialAmount,
    LocalDate creationDate,
    LocalDate withdrawalDate,
    BigDecimal expectedBalance) {
}
