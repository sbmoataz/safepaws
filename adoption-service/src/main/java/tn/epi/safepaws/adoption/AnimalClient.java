package tn.epi.safepaws.adoption;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

/** Communication SYNCHRONE avec animal-service (le JWT est propagé). */
@FeignClient(name = "animal-service")
public interface AnimalClient {

    record Animal(Long id, String name, String species, boolean goodWithKids, boolean goodWithPets,
            boolean needsExperiencedOwner, boolean needsYard, Profile.Level activityLevel, String status) {}

    record Placement(String status, String caretakerEmail, Long cageId) {}

    @GetMapping("/api/animals")
    List<Animal> findAll(@RequestHeader(HttpHeaders.AUTHORIZATION) String auth);

    @GetMapping("/api/animals/{id}")
    Animal findById(@PathVariable("id") Long id, @RequestHeader(HttpHeaders.AUTHORIZATION) String auth);

    @PutMapping("/api/animals/{id}/placement")
    Animal place(@PathVariable("id") Long id, @RequestBody Placement placement,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth);
}
