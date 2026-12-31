package tn.epi.safepaws.adoption;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Entity @Getter @Setter
public class FosterPlacement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "family_id") private FosterFamily family;
    private Long animalId;
    private LocalDate startDate;
    private LocalDate endDate;
}
