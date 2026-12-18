package org.formation.proxibanque.mapper;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.entity.Client;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClientMapper {

    private final CompteMapper compteMapper; // réutilisé pour les comptes

    public ClientDto toDto(Client c) {
        return new ClientDto(c.getId(), c.getNom(), c.getPrenom(), c.getAdresse(), c.getCodePostal(),
                c.getVille(), c.getTelephone(),
                compteMapper.toDto(c.getCompteCourant()), compteMapper.toDto(c.getCompteEpargne()));
    }

    public Client toEntity(ClientCreateDto dto) {
        Client c = new Client();
        updateEntity(c, dto);
        return c;
    }

    public void updateEntity(Client c, ClientCreateDto dto) { // créer et modifier
        c.setNom(dto.nom());
        c.setPrenom(dto.prenom());
        c.setAdresse(dto.adresse());
        c.setCodePostal(dto.codePostal());
        c.setVille(dto.ville());
        c.setTelephone(dto.telephone());
    }
}
