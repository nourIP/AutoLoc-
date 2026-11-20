package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDTO;

/**
 * Mapper manuel entre l'entité Agence et son DTO.
 * Respecte le patron Adapter (Chapitre 4 — Patrons de conception).
 */
public class AgenceMapper {

    private AgenceMapper() { /* classe utilitaire statique */ }

    /** Convertit une entité Agence en AgenceDTO. */
    public static AgenceDTO toDTO(Agence agence) {
        if (agence == null) return null;
        return AgenceDTO.builder()
                .idAgence(agence.getIdAgence())
                .nom(agence.getNom())
                .ville(agence.getVille())
                .adresse(agence.getAdresse())
                .telephone(agence.getTelephone())
                .build();
    }

    /** Convertit un AgenceDTO en entité Agence (sans les listes de relations). */
    public static Agence toEntity(AgenceDTO dto) {
        if (dto == null) return null;
        Agence agence = new Agence();
        agence.setIdAgence(dto.getIdAgence());
        agence.setNom(dto.getNom());
        agence.setVille(dto.getVille());
        agence.setAdresse(dto.getAdresse());
        agence.setTelephone(dto.getTelephone());
        return agence;
    }
}
