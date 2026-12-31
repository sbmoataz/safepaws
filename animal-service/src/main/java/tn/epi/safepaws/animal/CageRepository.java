package tn.epi.safepaws.animal;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface CageRepository extends JpaRepository<ShelterCage, Long> {
    /** Verrou : deux admissions simultanées ne peuvent pas dépasser la capacité. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from ShelterCage c where c.id = :id")
    Optional<ShelterCage> lockById(Long id);
}
