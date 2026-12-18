package org.formation.proxibanque.service;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.entity.Client;
import org.formation.proxibanque.entity.Conseiller;
import org.formation.proxibanque.mapper.ClientMapper;
import org.formation.proxibanque.repository.ClientRepository;
import org.formation.proxibanque.repository.ConseillerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClientServiceImplementation implements ClientService {

    private static final int MAX_CLIENTS_PAR_CONSEILLER = 10; // max de la spec

    private final ClientRepository clientRepository;
    private final ConseillerRepository conseillerRepository;
    private final ClientMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<ClientDto> listerParConseiller(Long conseillerId) {
        return clientRepository.findByConseillerIdAndActifTrue(conseillerId)
                .stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClientDto> lire(Long id) {
        return clientRepository.findByIdAndActifTrue(id).map(mapper::toDto);
    }

    @Override
    @Transactional
    public ClientDto creer(ClientCreateDto dto) {
        Conseiller conseiller = conseillerRepository.findById(dto.conseillerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conseiller introuvable"));
        if (clientRepository.countByConseillerIdAndActifTrue(conseiller.getId()) >= MAX_CLIENTS_PAR_CONSEILLER) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "Un conseiller gère au maximum " + MAX_CLIENTS_PAR_CONSEILLER + " clients");
        }
        Client client = mapper.toEntity(dto);
        client.setConseiller(conseiller);
        return mapper.toDto(clientRepository.save(client));
    }

    @Override
    @Transactional
    public Optional<ClientDto> modifier(Long id, ClientCreateDto dto) {
        return clientRepository.findByIdAndActifTrue(id).map(client -> {
            mapper.updateEntity(client, dto); // pas de save
            return mapper.toDto(client);
        });
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        Client client = clientRepository.findByIdAndActifTrue(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable"));
        if (client.getCompteCourant() != null) {
            client.getCompteCourant().getCartes().forEach(carte -> carte.setActive(false)); // cartes gardées mais désactivées
        }
        client.setCompteCourant(null);  // compte supprimé
        client.setCompteEpargne(null);  // idem
        client.setActif(false);         // client gardé, inactif
    }
}
