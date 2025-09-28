package dev.erik.investment_challenge.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.NoSuchElementException;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import dev.erik.investment_challenge.domain.Investment;
import dev.erik.investment_challenge.dto.InvestmentCreateDTO;
import dev.erik.investment_challenge.dto.InvestmentViewDTO;
import dev.erik.investment_challenge.dto.WithdrawDTO;
import dev.erik.investment_challenge.dto.WithdrawalResultDTO;
import dev.erik.investment_challenge.repository.InvestmentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvestmentService {

  private final InvestmentRepository investmentRepository;
  private static final BigDecimal MONTHLY_RATE = new BigDecimal("0.0052");

  @Transactional
  public Investment create(InvestmentCreateDTO dto) {
    if (dto.initialAmount().compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("O valor inicial do investimento deve ser positivo.");
    }
    if (dto.creationDate().isAfter(LocalDate.now())) {
      throw new IllegalArgumentException("A data de criação não pode ser no futuro.");
    }

    Investment investment = new Investment();
    investment.setOwner(dto.owner());
    investment.setInitialAmount(dto.initialAmount());
    investment.setCreationDate(dto.creationDate());

    return this.investmentRepository.save(investment);
  }

  public InvestmentViewDTO getById(Long id) {
    var investment = this.findInvestmentById(id);

    LocalDate targetDate = (investment.getWithdrawalDate() != null) ? investment.getWithdrawalDate() : LocalDate.now();
    BigDecimal gains = calculateGains(investment.getInitialAmount(), investment.getCreationDate(), targetDate);
    BigDecimal expectedBalance = investment.getInitialAmount().add(gains);

    return new InvestmentViewDTO(
        investment.getId(),
        investment.getOwner(),
        investment.getInitialAmount(),
        investment.getCreationDate(),
        investment.getWithdrawalDate(),
        expectedBalance.setScale(2, RoundingMode.HALF_UP));
  }

  @Transactional
  public WithdrawalResultDTO withdraw(Long id, WithdrawDTO dto) {
    Investment investment = this.findInvestmentById(id);

    if (investment.getWithdrawalDate() != null) {
      throw new IllegalStateException("Este investimento já foi sacado.");
    }
    if (dto.withdrawalDate().isBefore(investment.getCreationDate())) {
      throw new IllegalArgumentException("A data de saque não pode ser anterior à data de criação.");
    }
    if (dto.withdrawalDate().isAfter(LocalDate.now())) {
      throw new IllegalArgumentException("A data de saque não pode ser no futuro.");
    }

    // 1. Calcular ganhos até a data de saque
    BigDecimal gains = this.calculateGains(investment.getInitialAmount(), investment.getCreationDate(),
        dto.withdrawalDate());
    gains = gains.setScale(2, RoundingMode.HALF_UP);

    // 2. Calcular imposto sobre os ganhos
    Period investimentPeriod = Period.between(investment.getCreationDate(), dto.withdrawalDate());
    long years = investimentPeriod.getYears();
    BigDecimal tax = this.calculateTax(gains, years);
    tax = tax.setScale(2, RoundingMode.HALF_UP);

    // 3. Calcular valor liquido
    BigDecimal netAmount = investment.getInitialAmount().add(gains).subtract(tax);

    investment.setWithdrawalDate(dto.withdrawalDate());
    this.investmentRepository.save(investment);

    return new WithdrawalResultDTO(
        investment.getId(),
        investment.getInitialAmount(),
        gains,
        tax,
        netAmount,
        investment.getCreationDate(),
        dto.withdrawalDate());

  }

  @Transactional
  public Page<InvestmentViewDTO> listByOwner(String owner, Pageable pageable) {
    Page<Investment> investmentPage = this.investmentRepository.findByOwner(owner, pageable);

    return investmentPage.map(investment -> {
      LocalDate targetDate = (investment.getWithdrawalDate() != null) ? investment.getWithdrawalDate()
          : LocalDate.now();
      BigDecimal gains = calculateGains(investment.getInitialAmount(), investment.getCreationDate(), targetDate);
      BigDecimal expectedBalance = investment.getInitialAmount().add(gains);

      return new InvestmentViewDTO(
          investment.getId(),
          investment.getOwner(),
          investment.getInitialAmount(),
          investment.getCreationDate(),
          investment.getWithdrawalDate(),
          expectedBalance.setScale(2, RoundingMode.HALF_UP));
    });

  }

  private BigDecimal calculateGains(BigDecimal principal, LocalDate creationDate, LocalDate targetDate) {
    int months = Period.between(creationDate.withDayOfMonth(1), targetDate.withDayOfMonth(1)).getMonths() +
        Period.between(creationDate.withDayOfMonth(1), targetDate.withDayOfMonth(1)).getYears() * 12;

    if (months <= 0) {
      return BigDecimal.ZERO;
    }

    // Fórmula do Juros Compostos: M = C * (1 + i)^t
    // Ganhos = M - C
    BigDecimal totalAmount = principal.multiply((BigDecimal.ONE.add(MONTHLY_RATE)).pow(months));
    return totalAmount.subtract(principal);
  }

  private BigDecimal calculateTax(BigDecimal gains, long investmentAgeInYears) {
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

  private Investment findInvestmentById(Long id) {
    return investmentRepository.findById(id)
        .orElseThrow(() -> new NoSuchElementException("Investimento com ID " + id + " não encontrado."));
  }
}
