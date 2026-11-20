package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.mapper.EquipementMapper;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EquipementServiceImpl implements IEquipementService {

    private final IEquipementRepository equipementRepository;

    @Override
    public EquipementDTO create(EquipementDTO dto) {
        Equipement equipement = EquipementMapper.toEntity(dto);
        equipement.setIdEquipement(null);
        return EquipementMapper.toDTO(equipementRepository.save(equipement));
    }

    @Override
    public EquipementDTO findById(Long id) {
        return EquipementMapper.toDTO(
                equipementRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Equipement", id))
        );
    }

    @Override
    public List<EquipementDTO> findAll() {
        return equipementRepository.findAll()
                .stream()
                .map(EquipementMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EquipementDTO update(Long id, EquipementDTO dto) {
        Equipement existant = equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
        existant.setLibelle(dto.getLibelle());
        return EquipementMapper.toDTO(equipementRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!equipementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Equipement", id);
        }
        equipementRepository.deleteById(id);
    }
}
