package tn.epi.safepaws.adoption;

import jakarta.validation.constraints.NotNull;

/** Profil d'un adoptant ou d'une famille d'accueil, utilisé par le matching. */
public record Profile(@NotNull Housing housing, boolean hasChildren, boolean hasOtherPets, boolean experienced,
        @NotNull Level activityLevel) {
    public enum Housing { APARTMENT, HOUSE_WITH_YARD }
    public enum Level { LOW, MEDIUM, HIGH }
}
