package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;

/**
 * DTO de réponse riche pour une Réservation.
 * Utilisé à la fois en lecture (GET) et comme résultat des services d'affectation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDTO {

    private Long idReservation;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;

    private StatutReservation statut;

    // ---- Client ----
    private Long    clientId;
    private String  clientNom;
    private String  clientPrenom;
    private String  clientEmail;

    // ---- Véhicule ----
    private Long    vehiculeId;
    private String  vehiculeImmatriculation;
    private String  vehiculeMarque;
    private String  vehiculeModele;

    // ---- Contrat associé (peut être null) ----
    private Long    contratId;
}
