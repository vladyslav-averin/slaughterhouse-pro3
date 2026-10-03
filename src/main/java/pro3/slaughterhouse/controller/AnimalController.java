package pro3.slaughterhouse.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pro3.slaughterhouse.service.AnimalService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pro3.slaughterhouse.model.Animal;

import java.sql.SQLException;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/animals")
public class AnimalController {
    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @GetMapping("/{registrationNumber}")
    public ResponseEntity<Animal> getAnimalByRegistrationNumber(
            @PathVariable String registrationNumber) throws SQLException {

        Animal animal = animalService.getAnimalByRegistrationNumber(
                registrationNumber
        );

        if (animal == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(animal);
    }

    @GetMapping("/date/{date}")
    public List<Animal> getAnimalsByDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) throws SQLException {

        return animalService.getAnimalsByDate(date);
    }

    @GetMapping("/origin/{origin}")
    public List<Animal> getAnimalsByOrigin(
            @PathVariable String origin) throws SQLException {

        return animalService.getAnimalsByOrigin(origin);
    }

    @PostMapping
    public ResponseEntity<Animal> addAnimal(
            @RequestBody Animal animal) throws SQLException {

        animalService.addAnimal(animal);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{registrationNumber}")
                .buildAndExpand(animal.getRegistrationNumber())
                .encode()
                .toUri();

        return ResponseEntity.created(location).build();
    }
}