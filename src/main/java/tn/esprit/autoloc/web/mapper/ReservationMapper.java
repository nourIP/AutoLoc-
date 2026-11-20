package tn.esprit.autoloc.web.mapper;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;

/**
 * Mapper manuel entre l'entité Reservation et ses DTOs.
 */
public class ReservationMapper {

    private ReservationMapper() {}

    /** Entité → DTO de réponse enrichi (avec infos client, véhicule, contrat). */
    public static ReservationResponseDTO toResponseDTO(Reservation reservation) {
        if (reservation == null) return null;
        Client  client  = reservation.getClient();
        Vehicule vehicule = reservation.getVehicule();
        Contrat contrat = reservation.getContrat();
        return ReservationResponseDTO.builder()
                .idReservation(reservation.getIdReservation())
                .dateDebut(reservation.getDateDebut())
                .dateFin(reservation.getDateFin())
                .statut(reservation.getStatut())
                .clientId(client  != null ? client.getIdClient()       : null)
                .clientNom(client  != null ? client.getNom()            : null)
                .clientPrenom(client  != null ? client.getPrenom()          : null)
                .clientEmail(client  != null ? client.getEmail()           : null)
                .vehiculeId(vehicule != null ? vehicule.getIdVehicule()    : null)
                .vehiculeImmatriculation(vehicule != null ? vehicule.getImmatriculation() : null)
                .vehiculeMarque(vehicule != null ? vehicule.getMarque()          : null)
                .vehiculeModele(vehicule != null ? vehicule.getModele()          : null)
                .contratId(contrat  != null ? contrat.getIdContrat()       : null)
                .build();
    }

    /** DTO de requête → Entité Reservation (sans résoudre les FK — fait par le service). */
    public static Reservation toEntity(ReservationRequestDTO dto) {
        if (dto == null) return null;
        Reservation r = new Reservation();
        r.setDateDebut(dto.getDateDebut());
        r.setDateFin(dto.getDateFin());
        r.setStatut(dto.getStatut());
        // client et vehicule sont injectés par le service via clientId / vehiculeId
        if (dto.getClientId() != null) {
            Client c = new Client();
            c.setIdClient(dto.getClientId());
            r.setClient(c);
        }
        if (dto.getVehiculeId() != null) {
            Vehicule v = new Vehicule();
            v.setIdVehicule(dto.getVehiculeId());
            r.setVehicule(v);
        }
        return r;
    }
}
