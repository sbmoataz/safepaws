package tn.epi.safepaws.animal;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Getter @Setter
public class ShelterCage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String zone;
    private int capacity;
    private boolean quarantine;
}
