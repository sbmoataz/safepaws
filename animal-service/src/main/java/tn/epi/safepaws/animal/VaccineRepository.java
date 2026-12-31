package tn.epi.safepaws.animal;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VaccineRepository extends JpaRepository<VaccineSchedule, Long> {
    List<VaccineSchedule> findByAnimalId(Long animalId);
    List<VaccineSchedule> findByNextDueOnLessThanEqual(LocalDate limit);
}
