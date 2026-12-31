package tn.epi.safepaws.animal;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AnimalRepository extends JpaRepository<Animal, Long> {
    long countByCageId(Long cageId);
}
