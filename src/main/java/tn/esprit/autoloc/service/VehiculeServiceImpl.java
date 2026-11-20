package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;

    @Override
    public VehiculeDTO create(VehiculeDTO dto) {
        Vehicule vehicule = VehiculeMapper.toEntity(dto);
        vehicule.setIdVehicule(null);
        return VehiculeMapper.toDTO(vehiculeRepository.save(vehicule));
    }

    @Override
    public VehiculeDTO findById(Long id) {
        return VehiculeMapper.toDTO(
                vehiculeRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id))
        );
    }

    @Override
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll()
                .stream()
                .map(VehiculeMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public VehiculeDTO update(Long id, VehiculeDTO dto) {
        Vehicule existant = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
        existant.setImmatriculation(dto.getImmatriculation());
        existant.setMarque(dto.getMarque());
        existant.setModele(dto.getModele());
        existant.setCategorie(dto.getCategorie());
        existant.setTarifJournalier(dto.getTarifJournalier());
        existant.setStatut(dto.getStatut());
        return VehiculeMapper.toDTO(vehiculeRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    // ================================================================
    //  Affectation Services
    // ================================================================

    /**
     * Affecte un équipement existant à un véhicule (relation ManyToMany).
     */
    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));

        // Évite les doublons
        if (!vehicule.getEquipements().contains(equipement)) {
            vehicule.getEquipements().add(equipement);
            vehicule = vehiculeRepository.save(vehicule);
        }
        return VehiculeMapper.toDTO(vehicule);
    }

    /**
     * Crée une maintenance et l'affecte au véhicule identifié par son immatriculation.
     * Le statut du véhicule passe à MAINTENANCE.
     */
    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository
                .findByImmatriculationIgnoreCase(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicule introuvable avec l'immatriculation : " + immatriculation));

        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);

        vehicule.setStatut(StatutVehicule.MAINTENANCE);
        vehicule.getMaintenances().add(maintenance);
        vehicule = vehiculeRepository.save(vehicule);

        return VehiculeMapper.toDTO(vehicule);
    }
}
