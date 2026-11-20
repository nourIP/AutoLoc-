package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDTO;

/**
 * Mapper manuel entre l'entité Employe et son DTO.
 */
public class EmployeMapper {

    private EmployeMapper() {}

    public static EmployeDTO toDTO(Employe employe) {
        if (employe == null) return null;
        Agence agence = employe.getAgence();
        return EmployeDTO.builder()
                .idEmploye(employe.getIdEmploye())
                .nom(employe.getNom())
                .prenom(employe.getPrenom())
                .role(employe.getRole())
                .agenceId(agence != null ? agence.getIdAgence() : null)
                .agenceNom(agence != null ? agence.getNom() : null)
                .build();
    }

    public static Employe toEntity(EmployeDTO dto) {
        if (dto == null) return null;
        Employe employe = new Employe();
        employe.setIdEmploye(dto.getIdEmploye());
        employe.setNom(dto.getNom());
        employe.setPrenom(dto.getPrenom());
        employe.setRole(dto.getRole());
        if (dto.getAgenceId() != null) {
            Agence agence = new Agence();
            agence.setIdAgence(dto.getAgenceId());
            employe.setAgence(agence);
        }
        return employe;
    }
}
