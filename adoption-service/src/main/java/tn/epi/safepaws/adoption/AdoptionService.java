package tn.epi.safepaws.adoption;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.epi.safepaws.common.NotificationEvent;

@Service
@Transactional
public class AdoptionService {
    private final ApplicationRepository applications;
    private final PlacementRepository placements;
    private final AnimalClient animals;
    private final ApplicationEventPublisher events;

    public AdoptionService(ApplicationRepository applications, PlacementRepository placements,
            AnimalClient animals, ApplicationEventPublisher events) {
        this.applications = applications;
        this.placements = placements;
        this.animals = animals;
        this.events = events;
    }

    /** Vérification synchrone : l'animal doit exister et être adoptable. */
    public AdoptionApplication submit(Long animalId, Profile p, String username, String email, String auth) {
        var animal = Remote.call(() -> animals.findById(animalId, auth));
        if (!List.of("AVAILABLE", "IN_FOSTER").contains(animal.status())) {
            throw conflict("Animal non disponible à l'adoption");
        }
        var a = new AdoptionApplication();
        a.setAnimalId(animalId);
        a.setUsername(username);
        a.setEmail(email);
        a.setHousing(p.housing());
        a.setHasChildren(p.hasChildren());
        a.setHasOtherPets(p.hasOtherPets());
        a.setExperienced(p.experienced());
        a.setActivityLevel(p.activityLevel());
        a.setStatus(ApplicationStatus.SUBMITTED);
        applications.save(a);
        notifyApplicant(a);
        return a;
    }

    public AdoptionApplication move(Long id, ApplicationStatus next, String auth) {
        var a = get(id);
        if (!a.getStatus().canMoveTo(next)) {
            throw conflict("Transition interdite : " + a.getStatus() + " -> " + next);
        }
        a.setStatus(next);
        if (next == ApplicationStatus.COMPLETED) {
            complete(a, auth);
        }
        notifyApplicant(a);
        return a;
    }

    /** Clôture : certificat, fin d'accueil, autres demandes rejetées, animal ADOPTED et cage libérée. */
    private void complete(AdoptionApplication a, String auth) {
        a.setCompletedOn(LocalDate.now());
        a.setCertificateNumber("SP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        placements.findByAnimalIdAndEndDateIsNull(a.getAnimalId()).ifPresent(f -> f.setEndDate(LocalDate.now()));
        for (var other : applications.findByAnimalId(a.getAnimalId())) {
            if (!other.getId().equals(a.getId()) && other.getStatus() != ApplicationStatus.REJECTED) {
                other.setStatus(ApplicationStatus.REJECTED);
                notifyApplicant(other);
            }
        }
        applications.flush();
        // appel distant en dernier : s'il échoue, toute la transaction locale est annulée
        Remote.call(() -> animals.place(a.getAnimalId(),
                new AnimalClient.Placement("ADOPTED", a.getEmail(), null), auth));
    }

    public List<AdoptionApplication> list(String username, boolean staff) {
        return staff ? applications.findAll() : applications.findByUsername(username);
    }

    public String certificate(Long id, String username, boolean staff, String auth) {
        var a = get(id);
        if (!staff && !a.getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (a.getStatus() != ApplicationStatus.COMPLETED) throw conflict("Adoption non finalisée");
        var animal = Remote.call(() -> animals.findById(a.getAnimalId(), auth));
        return """
                SAFEPAWS - CERTIFICAT D'ADOPTION
                Numéro    : %s
                Animal    : %s (%s)
                Adoptant  : %s <%s>
                Date      : %s
                """.formatted(a.getCertificateNumber(), animal.name(), animal.species(),
                a.getUsername(), a.getEmail(), a.getCompletedOn());
    }

    private void notifyApplicant(AdoptionApplication a) {
        events.publishEvent(NotificationEvent.of("ADOPTION", a.getEmail(), "Votre demande d'adoption SafePaws",
                "Demande pour l'animal n° " + a.getAnimalId() + " : " + a.getStatus()));
    }

    private AdoptionApplication get(Long id) {
        return applications.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
    }

    private static ResponseStatusException conflict(String msg) {
        return new ResponseStatusException(HttpStatus.CONFLICT, msg);
    }
}
