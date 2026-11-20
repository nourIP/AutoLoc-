package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDTO;

/**
 * Mapper manuel entre l'entité Equipement et son DTO.
 */
public class EquipementMapper {

    private EquipementMapper() {}

    public static EquipementDTO toDTO(Equipement equipement) {
        if (equipement == null) return null;
        return EquipementDTO.builder()
                .idEquipement(equipement.getIdEquipement())
                .libelle(equipement.getLibelle())
                .build();
    }

    public static Equipement toEntity(EquipementDTO dto) {
        if (dto == null) return null;
        Equipement equipement = new Equipement();
        equipement.setIdEquipement(dto.getIdEquipement());
        equipement.setLibelle(dto.getLibelle());
        return equipement;
    }
}
