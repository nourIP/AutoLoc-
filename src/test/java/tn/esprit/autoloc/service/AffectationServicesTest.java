package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ConflictException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AffectationServicesTest {

    @Mock
    private IReservationRepository reservationRepository;
    @Mock
    private IClientRepository clientRepository;
    @Mock
    private IVehiculeRepository vehiculeRepository;
    @Mock
    private IContratRepository contratRepository;
    @Mock
    private IEquipementRepository equipementRepository;
    @Mock
    private IMaintenanceRepository maintenanceRepository;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    @InjectMocks
    private VehiculeServiceImpl vehiculeService;

    @InjectMocks
    private ContratServiceImpl contratService;

    private Client client;
    private Vehicule vehicule;
    private Reservation reservation;
    private Equipement equipement;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setIdClient(1L);
        client.setNom("Dupont");
        client.setPrenom("Jean");
        client.setEmail("jean.dupont@test.com");
        client.setNumPermis("PERMIS-123");
        client.setDateInscription(LocalDate.now());

        vehicule = new Vehicule();
        vehicule.setIdVehicule(10L);
        vehicule.setImmatriculation("123-TN-456");
        vehicule.setMarque("Renault");
        vehicule.setModele("Clio");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("75.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setEquipements(new ArrayList<>());
        vehicule.setMaintenances(new ArrayList<>());

        reservation = new Reservation();
        reservation.setIdReservation(100L);
        reservation.setDateDebut(LocalDate.now().plusDays(1));
        reservation.setDateFin(LocalDate.now().plusDays(5));
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        reservation.setVehicule(vehicule);

        equipement = new Equipement();
        equipement.setIdEquipement(50L);
        equipement.setLibelle("GPS Navigation");
    }

    // -------------------------------------------------------------
    // 1. affecterReservationAClient
    // -------------------------------------------------------------
    @Test
    @DisplayName("Service 1: affecterReservationAClient affecte le client trouvé par nom et prénom")
    void testAffecterReservationAClient_Success() {
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase("Dupont", "Jean"))
                .thenReturn(Optional.of(client));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));

        ReservationResponseDTO response = reservationService.affecterReservationAClient(100L, "Dupont", "Jean");

        assertNotNull(response);
        assertEquals(100L, response.getIdReservation());
        assertEquals("Dupont", response.getClientNom());
        assertEquals("Jean", response.getClientPrenom());
        verify(reservationRepository).save(reservation);
    }

    @Test
    @DisplayName("Service 1: affecterReservationAClient lance ResourceNotFoundException si client introuvable")
    void testAffecterReservationAClient_ClientNotFound() {
        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase("Inconnu", "Personne"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> reservationService.affecterReservationAClient(100L, "Inconnu", "Personne"));
    }

    // -------------------------------------------------------------
    // 2. affecterVehiculeAEquipement
    // -------------------------------------------------------------
    @Test
    @DisplayName("Service 2: affecterVehiculeAEquipement ajoute l'équipement au véhicule")
    void testAffecterVehiculeAEquipement_Success() {
        when(vehiculeRepository.findById(10L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(50L)).thenReturn(Optional.of(equipement));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(i -> i.getArgument(0));

        VehiculeDTO result = vehiculeService.affecterVehiculeAEquipement(10L, 50L);

        assertNotNull(result);
        assertEquals(10L, result.getIdVehicule());
        assertTrue(vehicule.getEquipements().contains(equipement));
        verify(vehiculeRepository).save(vehicule);
    }

    // -------------------------------------------------------------
    // 3. affecterMaintenanceAvehicule
    // -------------------------------------------------------------
    @Test
    @DisplayName("Service 3: affecterMaintenanceAvehicule crée une maintenance et change statut véhicule")
    void testAffecterMaintenanceAvehicule_Success() {
        when(vehiculeRepository.findByImmatriculationIgnoreCase("123-TN-456"))
                .thenReturn(Optional.of(vehicule));
        when(maintenanceRepository.save(any(Maintenance.class))).thenAnswer(i -> i.getArgument(0));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(i -> i.getArgument(0));

        VehiculeDTO result = vehiculeService.affecterMaintenanceAvehicule("Changement plaquettes frein", "123-TN-456");

        assertNotNull(result);
        assertEquals(StatutVehicule.MAINTENANCE, result.getStatut());
        assertEquals(1, vehicule.getMaintenances().size());
        assertEquals("Changement plaquettes frein", vehicule.getMaintenances().get(0).getDescription());
        verify(maintenanceRepository).save(any(Maintenance.class));
        verify(vehiculeRepository).save(vehicule);
    }

    // -------------------------------------------------------------
    // 4. affecterContratAReservation
    // -------------------------------------------------------------
    @Test
    @DisplayName("Service 4: affecterContratAReservation affecte à la première réservation sans contrat")
    void testAffecterContratAReservation_Success() {
        LocalDate signature = LocalDate.now();
        LocalDate debut = LocalDate.now().plusDays(1);
        LocalDate fin = LocalDate.now().plusDays(5);

        when(reservationRepository.findFirstByStatutAndContratIsNull(StatutReservation.EN_ATTENTE))
                .thenReturn(Optional.of(reservation));
        when(contratRepository.save(any(Contrat.class))).thenAnswer(i -> {
            Contrat c = i.getArgument(0);
            c.setIdContrat(200L);
            return c;
        });

        ContratDTO result = contratService.affecterContratAReservation(signature, debut, fin);

        assertNotNull(result);
        assertEquals(signature, result.getDateSignature());
        assertEquals(debut, result.getDateDebut());
        assertEquals(fin, result.getDateFin());
        assertEquals(100L, result.getReservationId());
        verify(contratRepository).save(any(Contrat.class));
    }

    @Test
    @DisplayName("Service 4: affecterContratAReservation lance ConflictException si aucune réservation dispo")
    void testAffecterContratAReservation_NoReservation() {
        LocalDate signature = LocalDate.now();
        LocalDate debut = LocalDate.now().plusDays(1);
        LocalDate fin = LocalDate.now().plusDays(5);

        when(reservationRepository.findFirstByStatutAndContratIsNull(StatutReservation.EN_ATTENTE))
                .thenReturn(Optional.empty());

        assertThrows(ConflictException.class,
                () -> contratService.affecterContratAReservation(signature, debut, fin));
    }

    // -------------------------------------------------------------
    // 5. creerReservationEtContratAssocie
    // -------------------------------------------------------------
    @Test
    @DisplayName("Service 5: creerReservationEtContratAssocie crée réservation + contrat associé")
    void testCreerReservationEtContratAssocie_Success() {
        ReservationWithContratRequestDTO request = ReservationWithContratRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(10L)
                .dateDebut(LocalDate.now().plusDays(2))
                .dateFin(LocalDate.now().plusDays(6))
                .statut(StatutReservation.CONFIRMEE)
                .dateSignatureContrat(LocalDate.now())
                .montantContrat(new BigDecimal("300.00"))
                .valideContrat(true)
                .build();

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(vehiculeRepository.findById(10L)).thenReturn(Optional.of(vehicule));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> {
            Reservation r = i.getArgument(0);
            if (r.getIdReservation() == null) r.setIdReservation(300L);
            return r;
        });
        when(contratRepository.save(any(Contrat.class))).thenAnswer(i -> {
            Contrat c = i.getArgument(0);
            c.setIdContrat(400L);
            return c;
        });

        ReservationResponseDTO response = reservationService.creerReservationEtContratAssocie(request);

        assertNotNull(response);
        assertEquals(300L, response.getIdReservation());
        assertEquals(1L, response.getClientId());
        assertEquals(10L, response.getVehiculeId());
        assertEquals(400L, response.getContratId());
        verify(reservationRepository, atLeastOnce()).save(any(Reservation.class));
        verify(contratRepository).save(any(Contrat.class));
    }
}
