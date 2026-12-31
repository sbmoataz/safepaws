package tn.epi.safepaws.animal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/** Passeport santé : conservé même après l'adoption. */
@Entity @Getter @Setter
public class MedicalRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne @JoinColumn(name = "animal_id") private Animal animal;
    private String microchipNumber;
    private boolean sterilized;
    private String allergies;
    private String treatments;
}
