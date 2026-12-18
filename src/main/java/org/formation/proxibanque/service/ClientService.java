package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;

import java.util.List;
import java.util.Optional;

public interface ClientService {
    List<ClientDto> listerParConseiller(Long conseillerId);
    Optional<ClientDto> lire(Long id);
    ClientDto creer(ClientCreateDto dto);
    Optional<ClientDto> modifier(Long id, ClientCreateDto dto);
    void supprimer(Long id);
}
