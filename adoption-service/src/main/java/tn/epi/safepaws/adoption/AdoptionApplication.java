package tn.epi.safepaws.adoption;

import jakarta.persistence.*;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class AdoptionApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long animalId;
    private String username;
    private String email;
    @Enumerated(EnumType.STRING) private Profile.Housing housing;
    private boolean hasChildren;
    private boolean hasOtherPets;
    private boolean experienced;
    @Enumerated(EnumType.STRING) private Profile.Level activityLevel;
    @Enumerated(EnumType.STRING) private ApplicationStatus status;
    private String certificateNumber;
    private LocalDate completedOn;
    @Version private Long version; // empêche deux décisions simultanées
}
