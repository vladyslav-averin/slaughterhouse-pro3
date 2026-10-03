package pro3.slaughterhouse.service;

import org.springframework.stereotype.Service;
import pro3.slaughterhouse.model.Animal;
import pro3.slaughterhouse.repository.AnimalDAO;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Service
public class AnimalServiceImpl implements AnimalService {
    private final AnimalDAO animalDAO;

    public AnimalServiceImpl(AnimalDAO animalDAO) {
        this.animalDAO = animalDAO;
    }

    @Override
    public void addAnimal(Animal animal) throws SQLException {
        animalDAO.addAnimal(animal);
    }

    @Override
    public Animal getAnimalByRegistrationNumber(String registrationNumber)
            throws SQLException {
        return animalDAO.getAnimalByRegistrationNumber(registrationNumber);
    }

    @Override
    public List<Animal> getAnimalsByDate(LocalDate date)
            throws SQLException {
        return animalDAO.getAnimalsByDate(date);
    }

    @Override
    public List<Animal> getAnimalsByOrigin(String origin)
            throws SQLException {
        return animalDAO.getAnimalsByOrigin(origin);
    }
}