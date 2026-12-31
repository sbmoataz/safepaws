package tn.epi.safepaws.animal;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Entity @Getter @Setter
public class VaccineSchedule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne @JoinColumn(name = "animal_id") private Animal animal;
    private String vaccineName;
    private int intervalDays;
    private LocalDate lastDoseOn;
    private LocalDate nextDueOn;
    private LocalDate lastRemindedOn;

    public void administer(LocalDate date) {
        lastDoseOn = date;
        nextDueOn = date.plusDays(intervalDays);
        lastRemindedOn = null;
    }
}
