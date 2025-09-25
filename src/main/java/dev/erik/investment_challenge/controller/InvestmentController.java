package dev.erik.investment_challenge.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.erik.investment_challenge.dto.InvestmentCreateDTO;
import dev.erik.investment_challenge.dto.InvestmentViewDTO;
import dev.erik.investment_challenge.service.InvestmentService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/investment")
@RequiredArgsConstructor
public class InvestmentController {
  private InvestmentService investmentService;

  @PostMapping
  public ResponseEntity<InvestmentViewDTO> create(@RequestBody InvestmentCreateDTO dto) {

    return ResponseEntity.created().body();
  }
}
