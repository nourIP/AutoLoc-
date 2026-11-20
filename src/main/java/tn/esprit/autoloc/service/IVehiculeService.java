package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.util.List;

public interface IVehiculeService {
    VehiculeDTO create(VehiculeDTO dto);
    VehiculeDTO findById(Long id);
    List<VehiculeDTO> findAll();
    VehiculeDTO update(Long id, VehiculeDTO dto);
    void deleteById(Long id);

    // ---- Affectation Services ----

    /** Affecte un équipement existant à un véhicule (relation ManyToMany). */
    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    /** Crée une maintenance et l'affecte au véhicule identifié par son immatriculation. */
    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);
}
