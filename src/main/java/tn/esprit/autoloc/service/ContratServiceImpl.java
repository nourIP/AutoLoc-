package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.exception.ConflictException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository     contratRepository;
    private final IReservationRepository reservationRepository;

    @Override
    @Transactional
    public ContratDTO create(ContratDTO dto) {
        Contrat contrat = ContratMapper.toEntity(dto);
        contrat.setIdContrat(null);

        // Résolution de la réservation si fournie
        if (dto.getReservationId() != null) {
            Reservation reservation = reservationRepository.findById(dto.getReservationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reservation", dto.getReservationId()));
            contrat.setReservation(reservation);
        }
        return ContratMapper.toDTO(contratRepository.save(contrat));
    }

    @Override
    public ContratDTO findById(Long id) {
        return ContratMapper.toDTO(
                contratRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Contrat", id))
        );
    }

    @Override
    public List<ContratDTO> findAll() {
        return contratRepository.findAll()
                .stream()
                .map(ContratMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ContratDTO update(Long id, ContratDTO dto) {
        Contrat existant = contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
        existant.setDateSignature(dto.getDateSignature());
        existant.setDateDebut(dto.getDateDebut());
        existant.setDateFin(dto.getDateFin());
        existant.setMontantTotal(dto.getMontantTotal());
        existant.setValide(dto.isValide());
        if (dto.getReservationId() != null) {
            Reservation reservation = reservationRepository.findById(dto.getReservationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reservation", dto.getReservationId()));
            existant.setReservation(reservation);
        }
        return ContratMapper.toDTO(contratRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }
        contratRepository.deleteById(id);
    }

    // ================================================================
    //  Affectation Service
    // ================================================================

    /**
     * Crée un contrat avec les dates données et l'affecte à la première réservation
     * en statut EN_ATTENTE sans contrat existant.
     */
    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature,
                                                   LocalDate dateDebut,
                                                   LocalDate dateFin) {
        if (dateFin != null && dateDebut != null && dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException(
                    "La date de fin ne peut pas être antérieure à la date de début");
        }

        Reservation reservation = reservationRepository
                .findFirstByStatutAndContratIsNull(StatutReservation.EN_ATTENTE)
                .orElseThrow(() -> new ConflictException(
                        "Aucune réservation en attente sans contrat trouvée"));

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature != null ? dateSignature : LocalDate.now());
        contrat.setDateDebut(dateDebut);
        contrat.setDateFin(dateFin);
        contrat.setMontantTotal(BigDecimal.ZERO);
        contrat.setValide(true);
        contrat.setReservation(reservation);

        return ContratMapper.toDTO(contratRepository.save(contrat));
    }
}
