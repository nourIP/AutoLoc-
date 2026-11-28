package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    /** Première réservation sans contrat associé dans un statut donné. */
    Optional<Reservation> findFirstByStatutAndContratIsNull(StatutReservation statut);

    /** Réservations dans un statut donné dont la date de fin est atteinte ou dépassée. */
    List<Reservation> findByStatutAndDateFinLessThanEqual(StatutReservation statut, LocalDate dateFin);
}
