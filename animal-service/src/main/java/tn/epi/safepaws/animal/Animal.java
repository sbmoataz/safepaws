package tn.epi.safepaws.animal;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Entity @Getter @Setter
public class Animal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Enumerated(EnumType.STRING) private Species species;
    private String breed;
    private int ageMonths;
    @Enumerated(EnumType.STRING) private Sex sex;
    private String intakeCondition;
    private String photoUrl;
    private boolean goodWithKids;
    private boolean goodWithPets;
    private boolean needsExperiencedOwner;
    private boolean needsYard;
    @Enumerated(EnumType.STRING) private ActivityLevel activityLevel;
    @Enumerated(EnumType.STRING) private AnimalStatus status;
    private String caretakerEmail; // famille d'accueil ou adoptant : destinataire des rappels
    @ManyToOne @JoinColumn(name = "cage_id") private ShelterCage cage;
    private LocalDate intakeDate;
}
