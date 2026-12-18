package org.formation.proxibanque.service;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.CompteDto;
import org.formation.proxibanque.mapper.CompteMapper;
import org.formation.proxibanque.repository.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompteServiceImplementation implements CompteService {

    private final CompteRepository compteRepository;
    private final CompteMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public Optional<CompteDto> lire(String numero) {
        return compteRepository.findByNumero(numero).map(mapper::toDto);
    }
}