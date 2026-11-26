package pro3.slaughterhouse.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pro3.slaughterhouse.model.Animal;

import java.time.LocalDate;
import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, String> {
    List<Animal> findByArrivalDate(LocalDate date);
    List<Animal> findByOrigin(String origin);
}
