package org.formation.proxibanque.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.CompteDto;
import org.formation.proxibanque.dto.VirementDto;
import org.formation.proxibanque.service.CompteService;
import org.springframework.http.HttpStatus;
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

    @PostMapping("virements")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void virement(@RequestBody @Valid VirementDto dto) {
        service.virement(dto);
    }
}
