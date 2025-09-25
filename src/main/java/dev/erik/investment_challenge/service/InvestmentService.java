package dev.erik.investment_challenge.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;

import org.springframework.stereotype.Service;

import dev.erik.investment_challenge.repository.InvestmentRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvestmentService {

  private InvestmentRepository investmentRepository;

  private static final BigDecimal MONTHLY_RATE = new BigDecimal("0.0052");

  // Lógica de CRUD

  public BigDecimal calculateGains(BigDecimal principal, LocalDate creationDate, LocalDate targetDate) {
    int months = Period.between(creationDate, targetDate).getYears() * 12 +
        Period.between(creationDate, targetDate).getMonths();

    if (months <= 0) {
      return BigDecimal.ZERO;
    }

    // Fórmula do Juros Compostos: M = C * (1 + i)^t
    // Ganhos = M - C
    BigDecimal totalAmount = principal.multiply((BigDecimal.ONE.add(MONTHLY_RATE)).pow(months));
    return totalAmount;
  }

  public BigDecimal calculateTax(BigDecimal gains, long investmentAgeInYears) {
    BigDecimal taxRate;
    if (investmentAgeInYears < 1) {
      taxRate = new BigDecimal("0.225");
    } else if (investmentAgeInYears < 2) {
      taxRate = new BigDecimal("0.185");
    } else {
      taxRate = new BigDecimal("0.15");
    }

    return gains.multiply(taxRate);
  }
}
