package tn.epi.safepaws.animal;

import java.time.LocalDate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.epi.safepaws.common.NotificationEvent;

/** Détecte chaque jour les rappels à venir (7 jours) ou en retard. Relance au plus une fois par semaine. */
@Component
public class VaccineReminderJob {
    private final VaccineRepository vaccines;
    private final ApplicationEventPublisher events;

    public VaccineReminderJob(VaccineRepository vaccines, ApplicationEventPublisher events) {
        this.vaccines = vaccines;
        this.events = events;
    }

    @Scheduled(cron = "${app.vaccine.cron}")
    @Transactional
    public void remind() {
        var today = LocalDate.now();
        for (var v : vaccines.findByNextDueOnLessThanEqual(today.plusDays(7))) {
            if (v.getLastRemindedOn() != null && v.getLastRemindedOn().isAfter(today.minusDays(7))) continue;
            var state = v.getNextDueOn().isBefore(today) ? "en retard" : "à venir";
            events.publishEvent(NotificationEvent.of("VACCINE", v.getAnimal().getCaretakerEmail(),
                    "Rappel de vaccin " + state + " : " + v.getAnimal().getName(),
                    v.getVaccineName() + " - échéance le " + v.getNextDueOn()));
            v.setLastRemindedOn(today);
        }
    }
}
