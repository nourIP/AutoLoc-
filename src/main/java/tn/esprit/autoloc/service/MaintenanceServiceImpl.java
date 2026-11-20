package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.mapper.MaintenanceMapper;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository    vehiculeRepository;

    @Override
    public MaintenanceDTO create(MaintenanceDTO dto) {
        Maintenance maintenance = MaintenanceMapper.toEntity(dto);
        maintenance.setIdMaintenance(null);
        if (dto.getVehiculeId() != null) {
            Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", dto.getVehiculeId()));
            maintenance.setVehicule(vehicule);
        }
        return MaintenanceMapper.toDTO(maintenanceRepository.save(maintenance));
    }

    @Override
    public MaintenanceDTO findById(Long id) {
        return MaintenanceMapper.toDTO(
                maintenanceRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id))
        );
    }

    @Override
    public List<MaintenanceDTO> findAll() {
        return maintenanceRepository.findAll()
                .stream()
                .map(MaintenanceMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MaintenanceDTO update(Long id, MaintenanceDTO dto) {
        Maintenance existante = maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
        if (dto.getDateFin() != null && dto.getDateDebut() != null
                && dto.getDateFin().isBefore(dto.getDateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin ne peut pas être antérieure à la date de début");
        }
        existante.setDateDebut(dto.getDateDebut());
        existante.setDateFin(dto.getDateFin());
        existante.setDescription(dto.getDescription());
        if (dto.getVehiculeId() != null) {
            Vehicule vehicule = vehiculeRepository.findById(dto.getVehiculeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", dto.getVehiculeId()));
            existante.setVehicule(vehicule);
        }
        return MaintenanceMapper.toDTO(maintenanceRepository.save(existante));
    }

    @Override
    public void deleteById(Long id) {
        if (!maintenanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance", id);
        }
        maintenanceRepository.deleteById(id);
    }
}
