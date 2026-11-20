package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

/**
 * Mapper manuel entre l'entité Vehicule et son DTO.
 */
public class VehiculeMapper {

    private VehiculeMapper() {}

    public static VehiculeDTO toDTO(Vehicule vehicule) {
        if (vehicule == null) return null;
        Agence agence = vehicule.getAgence();
        return VehiculeDTO.builder()
                .idVehicule(vehicule.getIdVehicule())
                .immatriculation(vehicule.getImmatriculation())
                .marque(vehicule.getMarque())
                .modele(vehicule.getModele())
                .categorie(vehicule.getCategorie())
                .tarifJournalier(vehicule.getTarifJournalier())
                .statut(vehicule.getStatut())
                .agenceId(agence != null ? agence.getIdAgence() : null)
                .agenceNom(agence != null ? agence.getNom() : null)
                .build();
    }

    public static Vehicule toEntity(VehiculeDTO dto) {
        if (dto == null) return null;
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(dto.getIdVehicule());
        vehicule.setImmatriculation(dto.getImmatriculation());
        vehicule.setMarque(dto.getMarque());
        vehicule.setModele(dto.getModele());
        vehicule.setCategorie(dto.getCategorie());
        vehicule.setTarifJournalier(dto.getTarifJournalier());
        vehicule.setStatut(dto.getStatut());
        // L'agence est résolue par le service (via agenceId)
        if (dto.getAgenceId() != null) {
            Agence agence = new Agence();
            agence.setIdAgence(dto.getAgenceId());
            vehicule.setAgence(agence);
        }
        return vehicule;
    }
}
