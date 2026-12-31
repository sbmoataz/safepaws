package tn.epi.safepaws.adoption;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<AdoptionApplication, Long> {
    List<AdoptionApplication> findByUsername(String username);
    List<AdoptionApplication> findByAnimalId(Long animalId);
}
