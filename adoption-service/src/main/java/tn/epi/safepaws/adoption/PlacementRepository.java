package tn.epi.safepaws.adoption;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlacementRepository extends JpaRepository<FosterPlacement, Long> {
    long countByFamilyIdAndEndDateIsNull(Long familyId);
    Optional<FosterPlacement> findByAnimalIdAndEndDateIsNull(Long animalId);
}
