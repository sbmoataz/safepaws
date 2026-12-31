package tn.epi.safepaws.animal;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/** Pattern DTO entre la présentation et le métier. */
public final class Dtos {
    private Dtos() {}

    public record AnimalRequest(@NotBlank String name, @NotNull Species species, String breed,
            @PositiveOrZero int ageMonths, @NotNull Sex sex, @NotBlank String intakeCondition, String photoUrl,
            boolean goodWithKids, boolean goodWithPets, boolean needsExperiencedOwner, boolean needsYard,
            @NotNull ActivityLevel activityLevel, boolean quarantine, @NotNull Long cageId) {}

    /** L'e-mail du gardien n'est volontairement pas exposé. */
    public record AnimalResponse(Long id, String name, Species species, String breed, int ageMonths, Sex sex,
            String photoUrl, boolean goodWithKids, boolean goodWithPets, boolean needsExperiencedOwner,
            boolean needsYard, ActivityLevel activityLevel, AnimalStatus status, String cageCode) {
        static AnimalResponse from(Animal a) {
            return new AnimalResponse(a.getId(), a.getName(), a.getSpecies(), a.getBreed(), a.getAgeMonths(),
                    a.getSex(), a.getPhotoUrl(), a.isGoodWithKids(), a.isGoodWithPets(),
                    a.isNeedsExperiencedOwner(), a.isNeedsYard(), a.getActivityLevel(), a.getStatus(),
                    a.getCage() == null ? null : a.getCage().getCode());
        }
    }

    public record PlacementRequest(@NotNull AnimalStatus status, String caretakerEmail, Long cageId) {}
    public record CageResponse(Long id, String code, String zone, int capacity, long occupied, boolean quarantine) {}
    public record MedicalRequest(String microchipNumber, boolean sterilized, String allergies, String treatments) {}
    public record MedicalResponse(Long animalId, String microchipNumber, boolean sterilized, String allergies,
            String treatments) {
        static MedicalResponse from(MedicalRecord r) {
            return new MedicalResponse(r.getAnimal().getId(), r.getMicrochipNumber(), r.isSterilized(),
                    r.getAllergies(), r.getTreatments());
        }
    }
    public record VaccineRequest(@NotBlank String vaccineName, @Positive int intervalDays,
            @NotNull @PastOrPresent LocalDate lastDoseOn) {}
    public record VaccineResponse(Long id, String vaccineName, LocalDate lastDoseOn, LocalDate nextDueOn,
            boolean overdue) {
        static VaccineResponse from(VaccineSchedule v) {
            return new VaccineResponse(v.getId(), v.getVaccineName(), v.getLastDoseOn(), v.getNextDueOn(),
                    v.getNextDueOn().isBefore(LocalDate.now()));
        }
    }
}
