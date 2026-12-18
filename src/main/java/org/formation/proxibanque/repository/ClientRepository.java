package org.formation.proxibanque.repository;

import org.formation.proxibanque.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    List<Client> findByConseillerIdAndActifTrue(Long conseillerId);
    long countByConseillerIdAndActifTrue(Long conseillerId);
    Optional<Client> findByIdAndActifTrue(Long id);
}