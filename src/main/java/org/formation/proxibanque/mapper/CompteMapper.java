package org.formation.proxibanque.mapper;

import org.formation.proxibanque.dto.CompteDto;
import org.formation.proxibanque.entity.Compte;
import org.springframework.stereotype.Component;

@Component
public class CompteMapper {

    public CompteDto toDto(Compte c) {
        if (c == null) return null;
        return new CompteDto(c.getNumero(), c.getClass().getSimpleName(),
                c.getSolde(), c.getSoldeMinimum());
    }
}