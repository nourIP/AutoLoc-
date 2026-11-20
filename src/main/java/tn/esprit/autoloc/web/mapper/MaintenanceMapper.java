package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;

/**
 * Mapper manuel entre l'entité Maintenance et son DTO.
 */
public class MaintenanceMapper {

    private MaintenanceMapper() {}

    public static MaintenanceDTO toDTO(Maintenance maintenance) {
        if (maintenance == null) return null;
        Vehicule vehicule = maintenance.getVehicule();
        return MaintenanceDTO.builder()
                .idMaintenance(maintenance.getIdMaintenance())
                .dateDebut(maintenance.getDateDebut())
                .dateFin(maintenance.getDateFin())
                .description(maintenance.getDescription())
                .vehiculeId(vehicule != null ? vehicule.getIdVehicule() : null)
                .vehiculeImmatriculation(vehicule != null ? vehicule.getImmatriculation() : null)
                .build();
    }

    public static Maintenance toEntity(MaintenanceDTO dto) {
        if (dto == null) return null;
        Maintenance maintenance = new Maintenance();
        maintenance.setIdMaintenance(dto.getIdMaintenance());
        maintenance.setDateDebut(dto.getDateDebut());
        maintenance.setDateFin(dto.getDateFin());
        maintenance.setDescription(dto.getDescription());
        if (dto.getVehiculeId() != null) {
            Vehicule vehicule = new Vehicule();
            vehicule.setIdVehicule(dto.getVehiculeId());
            maintenance.setVehicule(vehicule);
        }
        return maintenance;
    }
}
