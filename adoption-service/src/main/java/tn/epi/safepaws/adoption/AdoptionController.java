package tn.epi.safepaws.adoption;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AdoptionController {

    public record ApplicationRequest(@NotNull Long animalId, @NotNull @Valid Profile profile) {}
    public record Match(Long animalId, String name, String species, int score) {}

    private final AdoptionService service;
    private final AnimalClient animals;

    public AdoptionController(AdoptionService service, AnimalClient animals) {
        this.service = service;
        this.animals = animals;
    }

    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public AdoptionApplication submit(@Valid @RequestBody ApplicationRequest r, @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return service.submit(r.animalId(), r.profile(), jwt.getSubject(), jwt.getClaimAsString("email"), auth);
    }

    /** Un utilisateur ne voit que ses demandes ; le personnel voit tout. */
    @GetMapping("/applications")
    public List<AdoptionApplication> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(jwt.getSubject(), isStaff(jwt));
    }

    @PutMapping("/applications/{id}/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public AdoptionApplication move(@PathVariable Long id, @PathVariable ApplicationStatus status,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return service.move(id, status, auth);
    }

    @GetMapping(value = "/applications/{id}/certificate", produces = "text/plain;charset=UTF-8")
    public String certificate(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return service.certificate(id, jwt.getSubject(), isStaff(jwt), auth);
    }

    @PostMapping("/matching")
    public List<Match> match(@Valid @RequestBody Profile profile,
            @RequestParam(required = false) String species,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return Remote.call(() -> animals.findAll(auth)).stream()
                .filter(a -> "AVAILABLE".equals(a.status()))
                .filter(a -> species == null || species.equalsIgnoreCase(a.species()))
                .map(a -> new Match(a.id(), a.name(), a.species(), Matching.score(a, profile)))
                .filter(x -> x.score() > 0)
                .sorted((x, y) -> y.score() - x.score())
                .toList();
    }

    private static boolean isStaff(Jwt jwt) { return jwt.getClaimAsStringList("roles").contains("ADMIN"); }
}
