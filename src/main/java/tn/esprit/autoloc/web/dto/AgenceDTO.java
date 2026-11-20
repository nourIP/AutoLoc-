package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour l'entité Agence (utilisé en entrée et en sortie).
 * - En entrée (POST/PUT) : champs validés avec Bean Validation
 * - En sortie (GET) : id exposé + champs métier
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgenceDTO {

    /** Identifiant (null en création, renseigné en réponse). */
    private Long idAgence;

    @NotBlank(message = "Le nom de l'agence est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    private String nom;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 50, message = "La ville ne doit pas dépasser 50 caractères")
    private String ville;

    @NotBlank(message = "L'adresse est obligatoire")
    @Size(max = 150, message = "L'adresse ne doit pas dépasser 150 caractères")
    private String adresse;

    @Pattern(regexp = "^[0-9+ \\-]{0,20}$",
             message = "Le numéro de téléphone n'est pas valide")
    private String telephone;
}
