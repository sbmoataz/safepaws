package tn.epi.safepaws.adoption;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface FamilyRepository extends JpaRepository<FosterFamily, Long> {
    Optional<FosterFamily> findByUsername(String username);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from FosterFamily f where f.id = :id")
    Optional<FosterFamily> lockById(Long id);
}
