package org.formation.proxibanque.controller;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.CompteDto;
import org.formation.proxibanque.service.CompteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("comptes")
@RequiredArgsConstructor
public class CompteController {

    private final CompteService service;

    @GetMapping("{numero}")
    ResponseEntity<CompteDto> lire(@PathVariable String numero) {
        return service.lire(numero).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}