package org.formation.proxibanque.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type_compte")
@Getter
@Setter @NoArgsConstructor
public abstract class Compte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String numero; // numéro de compte, obligatoire et unique

    @Column(precision = 10, scale = 2) // 10 chiffres max pour le solde, au centime près
    private BigDecimal solde = BigDecimal.ZERO;

    private LocalDate dateOuverture;

    public abstract BigDecimal getSoldeMinimum();
}