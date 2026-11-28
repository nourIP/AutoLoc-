package tn.esprit.autoloc.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.annotation.Scheduled;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchedulerServicesTest {

    @Mock
    private IContratRepository contratRepository;

    @Mock
    private IReservationRepository reservationRepository;

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @InjectMocks
    private ContratSchedulerService contratSchedulerService;

    @InjectMocks
    private VehiculeSchedulerService vehiculeSchedulerService;

    @Test
    @DisplayName("ContratSchedulerService: identifie les contrats expirant sous 48h avec cron 0 0 7 * * *")
    void testIdentifierContratsExpirantSous48Heures() throws NoSuchMethodException {
        Method method = ContratSchedulerService.class.getMethod("identifierContratsExpirantSous48Heures");
        Scheduled scheduled = method.getAnnotation(Scheduled.class);
        assertNotNull(scheduled);
        assertEquals("0 0 7 * * *", scheduled.cron());

        LocalDate today = LocalDate.now();
        LocalDate limit = today.plusDays(2);

        Reservation reservation = new Reservation();
        reservation.setIdReservation(10L);

        Contrat contrat = new Contrat();
        contrat.setIdContrat(1L);
        contrat.setDateFin(today.plusDays(1));
        contrat.setValide(true);
        contrat.setReservation(reservation);

        when(contratRepository.findByValideTrueAndDateFinBetween(today, limit))
                .thenReturn(List.of(contrat));

        contratSchedulerService.identifierContratsExpirantSous48Heures();

        verify(contratRepository).findByValideTrueAndDateFinBetween(today, limit);
    }

    @Test
    @DisplayName("ContratSchedulerService: gère le cas sans contrat expirant")
    void testIdentifierContratsExpirantSous48Heures_Vide() {
        LocalDate today = LocalDate.now();
        LocalDate limit = today.plusDays(2);

        when(contratRepository.findByValideTrueAndDateFinBetween(today, limit))
                .thenReturn(Collections.emptyList());

        contratSchedulerService.identifierContratsExpirantSous48Heures();

        verify(contratRepository).findByValideTrueAndDateFinBetween(today, limit);
    }

    @Test
    @DisplayName("VehiculeSchedulerService: cloture la location (TERMINEE) et remet le véhicule DISPONIBLE à 1h")
    void testCloturerLocationsTerminees() throws NoSuchMethodException {
        Method method = VehiculeSchedulerService.class.getMethod("cloturerLocationsTerminees");
        Scheduled scheduled = method.getAnnotation(Scheduled.class);
        assertNotNull(scheduled);
        assertEquals("0 0 1 * * *", scheduled.cron());

        LocalDate today = LocalDate.now();

        Vehicule vehiculeLoue = new Vehicule();
        vehiculeLoue.setIdVehicule(20L);
        vehiculeLoue.setImmatriculation("200-TN-100");
        vehiculeLoue.setStatut(StatutVehicule.LOUE);

        Reservation reservation = new Reservation();
        reservation.setIdReservation(5L);
        reservation.setDateFin(today);
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setVehicule(vehiculeLoue);

        when(reservationRepository.findByStatutAndDateFinLessThanEqual(StatutReservation.CONFIRMEE, today))
                .thenReturn(List.of(reservation));

        vehiculeSchedulerService.cloturerLocationsTerminees();

        assertEquals(StatutReservation.TERMINEE, reservation.getStatut());
        assertEquals(StatutVehicule.DISPONIBLE, vehiculeLoue.getStatut());
        verify(reservationRepository).save(reservation);
        verify(vehiculeRepository).save(vehiculeLoue);
    }

    @Test
    @DisplayName("VehiculeSchedulerService: ne remet pas DISPONIBLE un véhicule en MAINTENANCE")
    void testCloturerLocationsTerminees_VehiculeEnMaintenance() {
        LocalDate today = LocalDate.now();

        Vehicule vehiculeMaintenance = new Vehicule();
        vehiculeMaintenance.setIdVehicule(21L);
        vehiculeMaintenance.setStatut(StatutVehicule.MAINTENANCE);

        Reservation reservation = new Reservation();
        reservation.setIdReservation(6L);
        reservation.setDateFin(today.minusDays(1));
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setVehicule(vehiculeMaintenance);

        when(reservationRepository.findByStatutAndDateFinLessThanEqual(StatutReservation.CONFIRMEE, today))
                .thenReturn(List.of(reservation));

        vehiculeSchedulerService.cloturerLocationsTerminees();

        assertEquals(StatutReservation.TERMINEE, reservation.getStatut());
        assertEquals(StatutVehicule.MAINTENANCE, vehiculeMaintenance.getStatut());
        verify(reservationRepository).save(reservation);
        verify(vehiculeRepository, never()).save(vehiculeMaintenance);
    }
}
