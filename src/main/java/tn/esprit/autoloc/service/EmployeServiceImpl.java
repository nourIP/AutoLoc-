package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.mapper.EmployeMapper;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final IAgenceRepository  agenceRepository;

    @Override
    public EmployeDTO create(EmployeDTO dto) {
        Employe employe = EmployeMapper.toEntity(dto);
        employe.setIdEmploye(null);
        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.getAgenceId()));
            employe.setAgence(agence);
        }
        return EmployeMapper.toDTO(employeRepository.save(employe));
    }

    @Override
    public EmployeDTO findById(Long id) {
        return EmployeMapper.toDTO(
                employeRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Employe", id))
        );
    }

    @Override
    public List<EmployeDTO> findAll() {
        return employeRepository.findAll()
                .stream()
                .map(EmployeMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EmployeDTO update(Long id, EmployeDTO dto) {
        Employe existant = employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
        existant.setNom(dto.getNom());
        existant.setPrenom(dto.getPrenom());
        existant.setRole(dto.getRole());
        if (dto.getAgenceId() != null) {
            Agence agence = agenceRepository.findById(dto.getAgenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.getAgenceId()));
            existant.setAgence(agence);
        }
        return EmployeMapper.toDTO(employeRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employe", id);
        }
        employeRepository.deleteById(id);
    }
}
