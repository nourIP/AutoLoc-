package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ContratDTO;

/**
 * Mapper manuel entre l'entité Contrat et son DTO.
 */
public class ContratMapper {

    private ContratMapper() {}

    public static ContratDTO toDTO(Contrat contrat) {
        if (contrat == null) return null;
        Reservation res = contrat.getReservation();
        return ContratDTO.builder()
                .idContrat(contrat.getIdContrat())
                .dateSignature(contrat.getDateSignature())
                .dateDebut(contrat.getDateDebut())
                .dateFin(contrat.getDateFin())
                .montantTotal(contrat.getMontantTotal())
                .valide(contrat.isValide())
                .reservationId(res != null ? res.getIdReservation() : null)
                .build();
    }

    public static Contrat toEntity(ContratDTO dto) {
        if (dto == null) return null;
        Contrat contrat = new Contrat();
        contrat.setIdContrat(dto.getIdContrat());
        contrat.setDateSignature(dto.getDateSignature());
        contrat.setDateDebut(dto.getDateDebut());
        contrat.setDateFin(dto.getDateFin());
        contrat.setMontantTotal(dto.getMontantTotal());
        contrat.setValide(dto.isValide());
        if (dto.getReservationId() != null) {
            Reservation r = new Reservation();
            r.setIdReservation(dto.getReservationId());
            contrat.setReservation(r);
        }
        return contrat;
    }
}
