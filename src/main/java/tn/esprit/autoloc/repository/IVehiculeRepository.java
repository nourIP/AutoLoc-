package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    /** Recherche un véhicule par son immatriculation (service d'affectation). */
    Optional<Vehicule> findByImmatriculationIgnoreCase(String immatriculation);
}
