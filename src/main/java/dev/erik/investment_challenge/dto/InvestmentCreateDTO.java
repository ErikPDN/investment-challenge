package dev.erik.investment_challenge.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvestmentCreateDTO(String owner, BigDecimal amount, LocalDate creationDate) {
}
