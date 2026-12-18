package org.formation.proxibanque.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter @NoArgsConstructor
public class Client {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) private String nom;
    @Column(nullable = false) private String prenom;
    private String adresse;
    private String codePostal;
    private String ville;
    private String telephone;
    private boolean actif = true;

    @ManyToOne(optional = false)
    @JoinColumn(name = "conseiller_id")
    private Conseiller conseiller;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private CompteCourant compteCourant;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private CompteEpargne compteEpargne;
}