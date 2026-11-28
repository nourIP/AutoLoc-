package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Contrat;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    /** Contrats valides dont la date de fin est comprise entre deux dates (incluses). */
    List<Contrat> findByValideTrueAndDateFinBetween(LocalDate dateDebut, LocalDate dateFin);
}