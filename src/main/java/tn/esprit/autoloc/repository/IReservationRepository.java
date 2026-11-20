package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    /** Première réservation sans contrat associé dans un statut donné. */
    Optional<Reservation> findFirstByStatutAndContratIsNull(StatutReservation statut);
}
