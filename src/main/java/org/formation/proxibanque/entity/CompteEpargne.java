package org.formation.proxibanque.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("EPARGNE")
@Getter @Setter @NoArgsConstructor
public class CompteEpargne extends Compte {

    @Column(precision = 5, scale = 4)
    private BigDecimal tauxRemuneration = new BigDecimal("0.03");

    @Override
    public BigDecimal getSoldeMinimum() {
        // un compte épargne ne peut être négatif
        return BigDecimal.ZERO;
    }
}