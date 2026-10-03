package pro3.slaughterhouse.repository;

import pro3.slaughterhouse.model.Animal;

import java.sql.SQLException;

import org.springframework.stereotype.Repository;
import pro3.slaughterhouse.database.DatabaseConnection;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;

@Repository
public class AnimalDAO {
    private final DatabaseConnection databaseConnection;

    public AnimalDAO(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public void addAnimal(Animal animal) throws SQLException {
        String sql = """
                INSERT INTO animals (
                    registration_number, arrival_date, weight, origin
                ) VALUES (?, ?, ?, ?)
                """;

        try (var connection = databaseConnection.getConnection();
             var statement = connection.prepareStatement(sql)) {

            statement.setString(1, animal.getRegistrationNumber());
            statement.setString(2, animal.getArrivalDate().toString());
            statement.setDouble(3, animal.getWeight());
            statement.setString(4, animal.getOrigin());

            statement.executeUpdate();
        }
    }

    public Animal getAnimalByRegistrationNumber(String registrationNumber)
            throws SQLException {

        String sql = """
                SELECT registration_number, arrival_date, weight, origin
                FROM animals
                WHERE registration_number = ?
                """;

        try (var connection = databaseConnection.getConnection();
             var statement = connection.prepareStatement(sql)) {

            statement.setString(1, registrationNumber);

            try (var result = statement.executeQuery()) {
                if (result.next()) {
                    return new Animal(
                            result.getString("registration_number"),
                            LocalDate.parse(result.getString("arrival_date")),
                            result.getDouble("weight"),
                            result.getString("origin")
                    );
                }
                return null;
            }
        }
    }

    public List<Animal> getAnimalsByDate(LocalDate date)
            throws SQLException {

        String sql = """
                SELECT registration_number, arrival_date, weight, origin
                FROM animals
                WHERE arrival_date = ?
                """;

        List<Animal> animals = new ArrayList<>();

        try (var connection = databaseConnection.getConnection();
             var statement = connection.prepareStatement(sql)) {

            statement.setString(1, date.toString());

            try (var result = statement.executeQuery()) {
                while (result.next()) {
                    animals.add(new Animal(
                            result.getString("registration_number"),
                            LocalDate.parse(result.getString("arrival_date")),
                            result.getDouble("weight"),
                            result.getString("origin")
                    ));
                }
            }
        }

        return animals;
    }

    public List<Animal> getAnimalsByOrigin(String origin)
            throws SQLException {

        String sql = """
                SELECT registration_number, arrival_date, weight, origin
                FROM animals
                WHERE origin = ?
                """;

        List<Animal> animals = new ArrayList<>();

        try (var connection = databaseConnection.getConnection();
             var statement = connection.prepareStatement(sql)) {

            statement.setString(1, origin);

            try (var result = statement.executeQuery()) {
                while (result.next()) {
                    animals.add(new Animal(
                            result.getString("registration_number"),
                            LocalDate.parse(result.getString("arrival_date")),
                            result.getDouble("weight"),
                            result.getString("origin")
                    ));
                }
            }
        }

        return animals;
    }
}