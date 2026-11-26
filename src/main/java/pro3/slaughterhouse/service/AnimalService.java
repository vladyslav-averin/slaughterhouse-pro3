package pro3.slaughterhouse.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pro3.slaughterhouse.model.Animal;
import pro3.slaughterhouse.repository.AnimalRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class AnimalService {
    private final AnimalRepository animals;

    public AnimalService(AnimalRepository animals) {
        this.animals = animals;
    }

    public void addAnimal(Animal animal) {
        if (animals.existsById(animal.getRegistrationNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Animal already registered");
        }
        animals.save(animal);
    }

    public Animal getAnimalByRegistrationNumber(String registrationNumber) {
        return animals.findById(registrationNumber).orElse(null);
    }

    public List<Animal> getAnimalsByDate(LocalDate date) {
        return animals.findByArrivalDate(date);
    }

    public List<Animal> getAnimalsByOrigin(String origin) {
        return animals.findByOrigin(origin);
    }
}
