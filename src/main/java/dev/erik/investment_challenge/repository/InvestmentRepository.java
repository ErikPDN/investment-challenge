package dev.erik.investment_challenge.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import dev.erik.investment_challenge.domain.Investment;

public interface InvestmentRepository extends JpaRepository<Investment, Long> {
  Page<Investment> findByOwner(String owner, Pageable pageable);
}
