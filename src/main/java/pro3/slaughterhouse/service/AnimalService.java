package pro3.slaughterhouse.service;

import pro3.slaughterhouse.model.Animal;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface AnimalService {
    void addAnimal(Animal animal) throws SQLException;

    Animal getAnimalByRegistrationNumber(String registrationNumber)
            throws SQLException;

    List<Animal> getAnimalsByDate(LocalDate date) throws SQLException;

    List<Animal> getAnimalsByOrigin(String origin) throws SQLException;
}