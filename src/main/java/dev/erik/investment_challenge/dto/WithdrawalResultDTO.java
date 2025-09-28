package dev.erik.investment_challenge.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WithdrawalResultDTO(
    Long investmentId,
    BigDecimal initialAmount,
    BigDecimal totalGains,
    BigDecimal taxPaid,
    BigDecimal netAmountWithdrawn,
    LocalDate creationDate,
    LocalDate withdrawalDate) {
}
