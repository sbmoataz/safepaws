package tn.epi.safepaws.adoption;

import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class FosterService {
    private final FamilyRepository families;
    private final PlacementRepository placements;
    private final AnimalClient animals;

    public FosterService(FamilyRepository families, PlacementRepository placements, AnimalClient animals) {
        this.families = families;
        this.placements = placements;
        this.animals = animals;
    }

    public FosterPlacement place(Long familyId, Long animalId, String auth) {
        var family = families.lockById(familyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Famille introuvable"));
        if (placements.countByFamilyIdAndEndDateIsNull(familyId) >= family.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Capacité d'accueil atteinte");
        }
        var animal = Remote.call(() -> animals.findById(animalId, auth));
        if (!"AVAILABLE".equals(animal.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Animal non disponible");
        }
        var placement = new FosterPlacement();
        placement.setFamily(family);
        placement.setAnimalId(animalId);
        placement.setStartDate(LocalDate.now());
        placements.saveAndFlush(placement);
        Remote.call(() -> animals.place(animalId,
                new AnimalClient.Placement("IN_FOSTER", family.getEmail(), null), auth));
        return placement;
    }

    /** Retour au refuge dans la cage choisie. */
    public FosterPlacement end(Long placementId, Long cageId, String auth) {
        var placement = placements.findById(placementId)
                .filter(x -> x.getEndDate() == null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Placement actif introuvable"));
        placement.setEndDate(LocalDate.now());
        Remote.call(() -> animals.place(placement.getAnimalId(),
                new AnimalClient.Placement("AVAILABLE", null, cageId), auth));
        return placement;
    }
}
