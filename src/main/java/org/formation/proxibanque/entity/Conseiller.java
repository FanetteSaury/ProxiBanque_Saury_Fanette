package org.formation.proxibanque.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor
public class Conseiller {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String nom;
    @Column(nullable = false) private String prenom;
// ne pas mettre de liste d'ids car java ne sait pas les gérer
    // porté par Client.conseiller(@ ManyToone)
}