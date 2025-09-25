package dev.erik.investment_challenge.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Investment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String owner;

  @Column(nullable = false)
  private BigDecimal initialAmount;

  @Column(nullable = false)
  private LocalDate creationDate;

  private LocalDate withdrawalDate;
}
