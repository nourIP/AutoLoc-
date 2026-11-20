package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;

import java.util.List;

public interface IReservationService {
    ReservationResponseDTO create(ReservationRequestDTO dto);
    ReservationResponseDTO findById(Long id);
    List<ReservationResponseDTO> findAll();
    ReservationResponseDTO update(Long id, ReservationRequestDTO dto);
    void deleteById(Long id);

    // ---- Affectation Services ----

    /**
     * Affecte un client à une réservation existante en le recherchant par nom et prénom.
     * @param idReservation identifiant de la réservation
     * @param nom           nom du client à rechercher
     * @param prenom        prénom du client à rechercher
     */
    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);

    /**
     * Crée simultanément une réservation et un contrat associé dans une même transaction.
     */
    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}
