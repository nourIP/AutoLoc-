package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository      clientRepository;
    private final IVehiculeRepository    vehiculeRepository;
    private final IContratRepository     contratRepository;

    @Override
    @Transactional
    public ReservationResponseDTO create(ReservationRequestDTO dto) {
        Reservation r = buildReservation(dto);
        return ReservationMapper.toResponseDTO(reservationRepository.save(r));
    }

    @Override
    public ReservationResponseDTO findById(Long id) {
        return ReservationMapper.toResponseDTO(
                reservationRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Reservation", id))
        );
    }

    @Override
    public List<ReservationResponseDTO> findAll() {
        return reservationRepository.findAll()
                .stream()
                .map(ReservationMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReservationResponseDTO update(Long id, ReservationRequestDTO dto) {
        Reservation existante = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        existante.setDateDebut(dto.getDateDebut());
        existante.setDateFin(dto.getDateFin());
        existante.setStatut(dto.getStatut());
        if (dto.getClientId() != null) {
            Client client = clientRepository.findById(dto.getClientId())
                    .orElseThrow(() -> new ResourceNotFoundException("Client", dto.getClientId()));
            existante.setClient(client);
        }
        if (dto.getVehiculeId() != null) {
            Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", dto.getVehiculeId()));
            existante.setVehicule(vehicule);
        }
        return ReservationMapper.toResponseDTO(reservationRepository.save(existante));
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
    }

    // ================================================================
    //  Affectation Services
    // ================================================================

    /**
     * Recherche un client par nom et prénom, puis l'affecte à la réservation.
     */
    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", idReservation));

        Client client = clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase(nom, prenom)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Client introuvable avec le nom : " + nom + " et le prénom : " + prenom));

        reservation.setClient(client);
        return ReservationMapper.toResponseDTO(reservationRepository.save(reservation));
    }

    /**
     * Crée une réservation ET son contrat associé dans une même transaction.
     */
    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        // 1. Résoudre client et véhicule
        Client client = clientRepository.findById(requestDTO.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", requestDTO.getClientId()));
        Vehicule vehicule = vehiculeRepository.findById(requestDTO.getVehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", requestDTO.getVehiculeId()));

        // 2. Créer la réservation
        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(requestDTO.getStatut() != null ? requestDTO.getStatut() : StatutReservation.EN_ATTENTE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation = reservationRepository.save(reservation);

        // 3. Créer et lier le contrat
        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.getDateSignatureContrat());
        contrat.setDateDebut(requestDTO.getDateDebut());
        contrat.setDateFin(requestDTO.getDateFin());
        contrat.setMontantTotal(requestDTO.getMontantContrat());
        contrat.setValide(requestDTO.isValideContrat());
        contrat.setReservation(reservation);
        contratRepository.save(contrat);

        // 4. Mettre à jour la réservation avec le contrat
        reservation.setContrat(contrat);
        return ReservationMapper.toResponseDTO(reservationRepository.save(reservation));
    }

    // ================================================================
    //  Méthode utilitaire
    // ================================================================
    private Reservation buildReservation(ReservationRequestDTO dto) {
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", dto.getClientId()));
        Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", dto.getVehiculeId()));

        Reservation r = new Reservation();
        r.setDateDebut(dto.getDateDebut());
        r.setDateFin(dto.getDateFin());
        r.setStatut(dto.getStatut());
        r.setClient(client);
        r.setVehicule(vehicule);
        return r;
    }
}
