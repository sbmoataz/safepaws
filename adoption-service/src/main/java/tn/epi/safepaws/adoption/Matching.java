package tn.epi.safepaws.adoption;

/** Score de compatibilité : critères éliminatoires, puis écart de niveau d'activité. */
public final class Matching {
    private Matching() {}

    public static int score(AnimalClient.Animal a, Profile p) {
        if (p.hasChildren() && !a.goodWithKids()
                || p.hasOtherPets() && !a.goodWithPets()
                || !p.experienced() && a.needsExperiencedOwner()
                || p.housing() == Profile.Housing.APARTMENT && a.needsYard()) {
            return 0;
        }
        return 100 - 25 * Math.abs(a.activityLevel().ordinal() - p.activityLevel().ordinal());
    }
}
