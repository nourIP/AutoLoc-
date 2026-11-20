package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDTO;

/**
 * Mapper manuel entre l'entité Paiement et son DTO.
 */
public class PaiementMapper {

    private PaiementMapper() {}

    public static PaiementDTO toDTO(Paiement paiement) {
        if (paiement == null) return null;
        Contrat contrat = paiement.getContrat();
        return PaiementDTO.builder()
                .idPaiement(paiement.getIdPaiement())
                .montant(paiement.getMontant())
                .datePaiement(paiement.getDatePaiement())
                .modePaiement(paiement.getModePaiement())
                .contratId(contrat != null ? contrat.getIdContrat() : null)
                .build();
    }
}
