package org.formation.proxibanque.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("COURANT")
@Getter @Setter @NoArgsConstructor
public class CompteCourant extends Compte {

    @Column(precision = 10, scale = 2)
    private BigDecimal decouvertAutorise = new BigDecimal("1000");

    // à la suppression du compte, les cartes restent en base (désactivées)
    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "compte_courant_id")
    private List<Carte> cartes = new ArrayList<>();

    @Override
    public BigDecimal getSoldeMinimum() {
        return decouvertAutorise.negate();   // 1000 → -1000
    }
}