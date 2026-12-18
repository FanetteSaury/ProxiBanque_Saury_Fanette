package org.formation.proxibanque.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompteDto(String numero, String type, BigDecimal solde, BigDecimal soldeMinimum) {
}