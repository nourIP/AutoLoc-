package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ContratDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratService {
    ContratDTO create(ContratDTO dto);
    ContratDTO findById(Long id);
    List<ContratDTO> findAll();
    ContratDTO update(Long id, ContratDTO dto);
    void deleteById(Long id);

    // ---- Affectation Service ----

    /**
     * Crée un contrat avec les dates données et l'affecte à la première réservation
     * en attente qui ne possède pas encore de contrat.
     *
     * @param dateSignature date de signature du contrat
     * @param dateDebut     date de début de la période couverte
     * @param dateFin       date de fin de la période couverte
     */
    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);
}
