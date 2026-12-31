package tn.epi.safepaws.adoption;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Getter @Setter
public class FosterFamily {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String email;
    private int capacity;
    private String preferredSpecies;
    @Enumerated(EnumType.STRING) private Profile.Housing housing;
    private boolean hasChildren;
    private boolean hasOtherPets;
    private boolean experienced;
    @Enumerated(EnumType.STRING) private Profile.Level activityLevel;

    public Profile profile() {
        return new Profile(housing, hasChildren, hasOtherPets, experienced, activityLevel);
    }
}
