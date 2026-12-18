package org.formation.proxibanque.service;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.CompteDto;
import org.formation.proxibanque.dto.VirementDto;
import org.formation.proxibanque.entity.Compte;
import org.formation.proxibanque.mapper.CompteMapper;
import org.formation.proxibanque.repository.CompteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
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

    @Override
    @Transactional
    public void virement(VirementDto dto) {
        if (dto.source().equals(dto.cible())) { // pas vers soi-même
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Comptes source et cible identiques");
        }
        Compte source = trouver(dto.source());
        Compte cible = trouver(dto.cible());

        BigDecimal nouveauSolde = source.getSolde().subtract(dto.montant());
        if (nouveauSolde.compareTo(source.getSoldeMinimum()) < 0) { // -1000 ou 0 selon le compte
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "Solde insuffisant");
        }
        source.setSolde(nouveauSolde);
        cible.setSolde(cible.getSolde().add(dto.montant()));
        // pas de save, dirty checking
    }

    private Compte trouver(String numero) {
        return compteRepository.findByNumero(numero)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable : " + numero));
    }
}
