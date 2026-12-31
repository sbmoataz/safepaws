package tn.epi.safepaws.adoption;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class FosterController {

    public record FamilyRequest(@Positive int capacity, String preferredSpecies, @NotNull @Valid Profile profile) {}

    private final FamilyRepository families;
    private final FosterService service;

    public FosterController(FamilyRepository families, FosterService service) {
        this.families = families;
        this.service = service;
    }

    @PostMapping("/foster-families")
    @ResponseStatus(HttpStatus.CREATED)
    public FosterFamily register(@Valid @RequestBody FamilyRequest r, @AuthenticationPrincipal Jwt jwt) {
        var f = new FosterFamily();
        f.setUsername(jwt.getSubject());
        f.setEmail(jwt.getClaimAsString("email"));
        f.setCapacity(r.capacity());
        f.setPreferredSpecies(r.preferredSpecies());
        f.setHousing(r.profile().housing());
        f.setHasChildren(r.profile().hasChildren());
        f.setHasOtherPets(r.profile().hasOtherPets());
        f.setExperienced(r.profile().experienced());
        f.setActivityLevel(r.profile().activityLevel());
        return families.save(f);
    }

    @GetMapping("/foster-families")
    @PreAuthorize("hasRole('ADMIN')")
    public List<FosterFamily> all() { return families.findAll(); }

    @PostMapping("/foster-families/{familyId}/placements/{animalId}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public FosterPlacement place(@PathVariable Long familyId, @PathVariable Long animalId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return service.place(familyId, animalId, auth);
    }

    @PutMapping("/placements/{id}/end")
    @PreAuthorize("hasRole('ADMIN')")
    public FosterPlacement end(@PathVariable Long id, @RequestParam Long cageId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return service.end(id, cageId, auth);
    }
}
