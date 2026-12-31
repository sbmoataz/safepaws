package tn.epi.safepaws.animal;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.epi.safepaws.animal.Dtos.*;

/** ADMIN = personnel du refuge. */
@RestController
@RequestMapping("/api")
public class AnimalController {
    private final AnimalService service;
    private final VaccineReminderJob job;

    public AnimalController(AnimalService service, VaccineReminderJob job) {
        this.service = service;
        this.job = job;
    }

    @GetMapping("/animals")
    public List<AnimalResponse> all() { return service.findAll(); }

    @GetMapping("/animals/{id}")
    public AnimalResponse one(@PathVariable Long id) { return service.findById(id); }

    @PostMapping("/animals")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public AnimalResponse intake(@Valid @RequestBody AnimalRequest r) { return service.intake(r); }

    @PutMapping("/animals/{id}/placement")
    @PreAuthorize("hasRole('ADMIN')")
    public AnimalResponse place(@PathVariable Long id, @Valid @RequestBody PlacementRequest r) {
        return service.place(id, r);
    }

    @GetMapping("/cages")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CageResponse> cages() { return service.cages(); }

    @GetMapping("/animals/{id}/medical-record")
    @PreAuthorize("hasRole('ADMIN')")
    public MedicalResponse medical(@PathVariable Long id) { return service.medical(id); }

    @PutMapping("/animals/{id}/medical-record")
    @PreAuthorize("hasRole('ADMIN')")
    public MedicalResponse updateMedical(@PathVariable Long id, @Valid @RequestBody MedicalRequest r) {
        return service.updateMedical(id, r);
    }

    @GetMapping("/animals/{id}/vaccines")
    public List<VaccineResponse> vaccines(@PathVariable Long id) { return service.vaccines(id); }

    @PostMapping("/animals/{id}/vaccines")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public VaccineResponse addVaccine(@PathVariable Long id, @Valid @RequestBody VaccineRequest r) {
        return service.addVaccine(id, r);
    }

    @PostMapping("/vaccines/{id}/administer")
    @PreAuthorize("hasRole('ADMIN')")
    public VaccineResponse administer(@PathVariable Long id) { return service.administer(id); }

    /** Déclenchement manuel, utile pour la démonstration. */
    @PostMapping("/vaccines/run-reminders")
    @PreAuthorize("hasRole('ADMIN')")
    public void runReminders() { job.remind(); }
}
