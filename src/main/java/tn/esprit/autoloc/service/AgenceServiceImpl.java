package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;

    @Override
    public AgenceDTO create(AgenceDTO dto) {
        Agence agence = AgenceMapper.toEntity(dto);
        agence.setIdAgence(null); // sécurité : pas d'id en création
        return AgenceMapper.toDTO(agenceRepository.save(agence));
    }

    @Override
    public AgenceDTO findById(Long id) {
        return AgenceMapper.toDTO(
                agenceRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Agence", id))
        );
    }

    @Override
    public List<AgenceDTO> findAll() {
        return agenceRepository.findAll()
                .stream()
                .map(AgenceMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AgenceDTO update(Long id, AgenceDTO dto) {
        Agence existante = agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
        existante.setNom(dto.getNom());
        existante.setVille(dto.getVille());
        existante.setAdresse(dto.getAdresse());
        existante.setTelephone(dto.getTelephone());
        return AgenceMapper.toDTO(agenceRepository.save(existante));
    }

    @Override
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
    }
}
