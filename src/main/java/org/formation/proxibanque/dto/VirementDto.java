package org.formation.proxibanque.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record VirementDto(@NotBlank String source,
                          @NotBlank String cible,
                          @NotNull @Positive BigDecimal montant) {
}