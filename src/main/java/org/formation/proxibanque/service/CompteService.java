package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.CompteDto;

import java.util.Optional;

public interface CompteService {
    Optional<CompteDto> lire(String numero); // optional pour éviter compte inexistant
}