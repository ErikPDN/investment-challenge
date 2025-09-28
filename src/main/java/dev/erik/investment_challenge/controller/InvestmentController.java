package dev.erik.investment_challenge.controller;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import dev.erik.investment_challenge.domain.Investment;
import dev.erik.investment_challenge.dto.InvestmentCreateDTO;
import dev.erik.investment_challenge.dto.InvestmentViewDTO;
import dev.erik.investment_challenge.dto.WithdrawDTO;
import dev.erik.investment_challenge.dto.WithdrawalResultDTO;
import dev.erik.investment_challenge.service.InvestmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/investments")
@RequiredArgsConstructor
public class InvestmentController {
  private final InvestmentService investmentService;

  @PostMapping
  public ResponseEntity<Investment> create(@RequestBody InvestmentCreateDTO dto) {
    Investment createdInvestment = this.investmentService.create(dto);
    URI location = ServletUriComponentsBuilder
        .fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(createdInvestment.getId())
        .toUri();

    return ResponseEntity.created(location).body(createdInvestment);
  }

  @GetMapping("/{id}")
  public ResponseEntity<InvestmentViewDTO> getById(@PathVariable Long id) {
    InvestmentViewDTO investmentViewDTO = this.investmentService.getById(id);
    return ResponseEntity.ok(investmentViewDTO);
  }

  @PostMapping("/{id}/withdraw")
  public ResponseEntity<WithdrawalResultDTO> withdraw(@PathVariable Long id, @Valid @RequestBody WithdrawDTO dto) {
    WithdrawalResultDTO result = this.investmentService.withdraw(id, dto);

    return ResponseEntity.ok(result);
  }

  @GetMapping
  public ResponseEntity<Page<InvestmentViewDTO>> listByOwner(
      @RequestParam String owner,
      Pageable pageable) {
    Page<InvestmentViewDTO> investments = this.investmentService.listByOwner(owner, pageable);
    return ResponseEntity.ok(investments);
  }
}
