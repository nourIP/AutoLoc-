package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Service planifié dédié à la libération des véhicules et à la clôture des locations terminées.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    /**
     * Exécuté chaque jour à 1h00 du matin : ferme les réservations confirmées arrivées à terme
     * (StatutReservation.TERMINEE) et remet le véhicule associé à StatutVehicule.DISPONIBLE.
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void cloturerLocationsTerminees() {
        LocalDate aujourdhui = LocalDate.now();
        List<Reservation> reservationsTerminees =
                reservationRepository.findByStatutAndDateFinLessThanEqual(StatutReservation.CONFIRMEE, aujourdhui);

        if (reservationsTerminees.isEmpty()) {
            log.info("[Scheduler 01h00] Aucune location confirmée arrivée à terme au {}.", aujourdhui);
            return;
        }

        for (Reservation reservation : reservationsTerminees) {
            reservation.setStatut(StatutReservation.TERMINEE);
            reservationRepository.save(reservation);

            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null && vehicule.getStatut() != StatutVehicule.MAINTENANCE) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);
                log.info("[Scheduler 01h00] Réservation #{} -> TERMINEE | Véhicule #{} ({}) -> DISPONIBLE",
                        reservation.getIdReservation(), vehicule.getIdVehicule(), vehicule.getImmatriculation());
            } else {
                log.info("[Scheduler 01h00] Réservation #{} -> TERMINEE (aucun véhicule mis à DISPONIBLE)",
                        reservation.getIdReservation());
            }
        }
    }
}
