package org.formation.proxibanque.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ClientCreateDto(@NotNull Long conseillerId, @NotBlank String nom, @NotBlank String prenom, String adresse, String codePostal, String ville, String telephone) {
}