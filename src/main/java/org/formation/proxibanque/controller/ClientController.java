package org.formation.proxibanque.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.ClientCreateDto;
import org.formation.proxibanque.dto.ClientDto;
import org.formation.proxibanque.service.ClientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService service;

    @GetMapping
    List<ClientDto> lister(@RequestParam Long conseillerId) {
        return service.listerParConseiller(conseillerId);
    }

    @GetMapping("{id}")
    ResponseEntity<ClientDto> lire(@PathVariable Long id) {
        return service.lire(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ClientDto creer(@RequestBody @Valid ClientCreateDto dto) {
        return service.creer(dto);
    }

    @PutMapping("{id}") // garde le même conseiller
    ResponseEntity<ClientDto> modifier(@PathVariable Long id, @RequestBody @Valid ClientCreateDto dto) {
        return service.modifier(id, dto).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
