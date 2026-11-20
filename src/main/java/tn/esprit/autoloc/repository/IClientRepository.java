package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Client;

import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {

    /** Recherche un client par son nom ET son prénom (service d'affectation). */
    Optional<Client> findByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);
}
