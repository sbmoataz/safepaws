package tn.epi.safepaws.animal;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.epi.safepaws.animal.Dtos.*;

@Service
@Transactional
public class AnimalService {
    private final AnimalRepository animals;
    private final CageRepository cages;
    private final MedicalRecordRepository records;
    private final VaccineRepository vaccines;

    public AnimalService(AnimalRepository animals, CageRepository cages, MedicalRecordRepository records,
            VaccineRepository vaccines) {
        this.animals = animals;
        this.cages = cages;
        this.records = records;
        this.vaccines = vaccines;
    }

    public List<AnimalResponse> findAll() { return animals.findAll().stream().map(AnimalResponse::from).toList(); }

    public AnimalResponse findById(Long id) { return AnimalResponse.from(get(id)); }

    /** Admission : l'animal reçoit une cage compatible et un dossier médical vide. */
    public AnimalResponse intake(AnimalRequest r) {
        var a = new Animal();
        a.setName(r.name());
        a.setSpecies(r.species());
        a.setBreed(r.breed());
        a.setAgeMonths(r.ageMonths());
        a.setSex(r.sex());
        a.setIntakeCondition(r.intakeCondition());
        a.setPhotoUrl(r.photoUrl());
        a.setGoodWithKids(r.goodWithKids());
        a.setGoodWithPets(r.goodWithPets());
        a.setNeedsExperiencedOwner(r.needsExperiencedOwner());
        a.setNeedsYard(r.needsYard());
        a.setActivityLevel(r.activityLevel());
        a.setStatus(r.quarantine() ? AnimalStatus.QUARANTINE : AnimalStatus.AVAILABLE);
        a.setIntakeDate(LocalDate.now());
        assignCage(a, r.cageId());
        animals.save(a);
        var record = new MedicalRecord();
        record.setAnimal(a);
        records.save(record);
        return AnimalResponse.from(a);
    }

    /** Placement en accueil, retour au refuge, fin de quarantaine ou adoption. */
    public AnimalResponse place(Long id, PlacementRequest r) {
        var a = get(id);
        if (a.getStatus() == AnimalStatus.ADOPTED) {
            throw conflict("Animal déjà adopté");
        }
        if (a.getStatus() == AnimalStatus.QUARANTINE && r.status() != AnimalStatus.AVAILABLE
                && r.status() != AnimalStatus.QUARANTINE) {
            throw conflict("Animal en quarantaine");
        }
        a.setStatus(r.status());
        a.setCaretakerEmail(r.caretakerEmail());
        if (r.status() == AnimalStatus.IN_FOSTER || r.status() == AnimalStatus.ADOPTED) {
            a.setCage(null); // la cage est libérée
        } else if (r.cageId() == null) {
            throw conflict("Une cage est obligatoire au refuge");
        } else {
            assignCage(a, r.cageId());
        }
        return AnimalResponse.from(a);
    }

    public List<CageResponse> cages() {
        return cages.findAll().stream().map(c -> new CageResponse(c.getId(), c.getCode(), c.getZone(),
                c.getCapacity(), animals.countByCageId(c.getId()), c.isQuarantine())).toList();
    }

    public MedicalResponse medical(Long animalId) { return MedicalResponse.from(record(animalId)); }

    public MedicalResponse updateMedical(Long animalId, MedicalRequest r) {
        var m = record(animalId);
        m.setMicrochipNumber(r.microchipNumber());
        m.setSterilized(r.sterilized());
        m.setAllergies(r.allergies());
        m.setTreatments(r.treatments());
        return MedicalResponse.from(m);
    }

    public List<VaccineResponse> vaccines(Long animalId) {
        return vaccines.findByAnimalId(animalId).stream().map(VaccineResponse::from).toList();
    }

    public VaccineResponse addVaccine(Long animalId, VaccineRequest r) {
        var v = new VaccineSchedule();
        v.setAnimal(get(animalId));
        v.setVaccineName(r.vaccineName());
        v.setIntervalDays(r.intervalDays());
        v.administer(r.lastDoseOn());
        return VaccineResponse.from(vaccines.save(v));
    }

    /** Rappel effectué : calcule la prochaine échéance. */
    public VaccineResponse administer(Long vaccineId) {
        var v = vaccines.findById(vaccineId).orElseThrow(() -> notFound("Vaccin introuvable"));
        v.administer(LocalDate.now());
        return VaccineResponse.from(v);
    }

    private void assignCage(Animal a, Long cageId) {
        var cage = cages.lockById(cageId).orElseThrow(() -> notFound("Cage introuvable"));
        if (cage.isQuarantine() != (a.getStatus() == AnimalStatus.QUARANTINE)) {
            throw conflict("Zone de quarantaine incompatible avec le statut de l'animal");
        }
        boolean sameCage = a.getCage() != null && a.getCage().getId().equals(cageId);
        if (!sameCage && animals.countByCageId(cageId) >= cage.getCapacity()) {
            throw conflict("Cage pleine");
        }
        a.setCage(cage);
    }

    private Animal get(Long id) { return animals.findById(id).orElseThrow(() -> notFound("Animal introuvable")); }

    private MedicalRecord record(Long animalId) {
        return records.findByAnimalId(animalId).orElseThrow(() -> notFound("Dossier introuvable"));
    }

    private static ResponseStatusException notFound(String msg) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, msg);
    }

    private static ResponseStatusException conflict(String msg) {
        return new ResponseStatusException(HttpStatus.CONFLICT, msg);
    }
}
