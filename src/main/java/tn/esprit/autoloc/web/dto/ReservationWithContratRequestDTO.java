package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.autoloc.domain.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de requête combinant la création d'une Réservation ET d'un Contrat associé.
 * Utilisé par le service d'affectation : creerReservationEtContratAssocie().
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationWithContratRequestDTO {

    // ---- Réservation ----
    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;

    @NotNull(message = "Le statut est obligatoire")
    private StatutReservation statut;

    @NotNull(message = "L'identifiant du client est obligatoire")
    private Long clientId;

    @NotNull(message = "L'identifiant du véhicule est obligatoire")
    private Long vehiculeId;

    // ---- Contrat ----
    @NotNull(message = "La date de signature du contrat est obligatoire")
    private LocalDate dateSignatureContrat;

    @NotNull(message = "Le montant total est obligatoire")
    @DecimalMin(value = "0.0", inclusive = true, message = "Le montant total doit être positif ou nul")
    private BigDecimal montantContrat;

    private boolean valideContrat;
}
