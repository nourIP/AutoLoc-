package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Service planifié dédié à la surveillance des contrats arrivant à échéance.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    /**
     * Exécuté tous les jours à 7h00 pour identifier les contrats valides
     * arrivant à échéance dans les 48 heures.
     */
    @Scheduled(cron = "0 0 7 * * *")
    @Transactional(readOnly = true)
    public void identifierContratsExpirantSous48Heures() {
        LocalDate aujourdhui = LocalDate.now();
        LocalDate limite48Heures = aujourdhui.plusDays(2);

        List<Contrat> contratsExpirants =
                contratRepository.findByValideTrueAndDateFinBetween(aujourdhui, limite48Heures);

        if (contratsExpirants.isEmpty()) {
            log.info("[Scheduler 07h00] Aucun contrat arrivant à échéance sous 48h (du {} au {}).",
                    aujourdhui, limite48Heures);
            return;
        }

        log.warn("[Scheduler 07h00] {} contrat(s) arrivant à échéance sous 48h (du {} au {}) :",
                contratsExpirants.size(), aujourdhui, limite48Heures);

        for (Contrat contrat : contratsExpirants) {
            Long reservationId = contrat.getReservation() != null
                    ? contrat.getReservation().getIdReservation()
                    : null;
            log.warn(" - Contrat #{} | dateFin={} | reservationId={}",
                    contrat.getIdContrat(), contrat.getDateFin(), reservationId);
        }
    }
}
