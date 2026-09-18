package pro3.slaughterhouse.service;

import org.springframework.stereotype.Service;
import pro3.slaughterhouse.database.DatabaseConnection;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class TraceabilityService {

    private final DatabaseConnection databaseConnection;

    public TraceabilityService(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public List<String> getAnimalsForProduct(String productRegistrationNumber)
            throws SQLException {

        String sql = """
                  SELECT DISTINCT p.animal_registration_number
                  FROM product_trays pt
                  JOIN parts p ON p.tray_number = pt.tray_number
                  WHERE pt.product_registration_number = ?
                  ORDER BY p.animal_registration_number
                  """;

        List<String> animals = new ArrayList<>();

        try (var connection = databaseConnection.getConnection();
             var statement = connection.prepareStatement(sql)) {

            statement.setString(1, productRegistrationNumber);

            try (var result = statement.executeQuery()) {
                while (result.next()) {
                    animals.add(result.getString("animal_registration_number"));
                }
            }
        }

        return animals;
    }

    public List<String> getProductsForAnimal(String animalRegistrationNumber)
            throws SQLException {

        String sql = """
                SELECT DISTINCT pt.product_registration_number
                FROM parts p
                JOIN product_trays pt ON pt.tray_number = p.tray_number
                WHERE p.animal_registration_number = ?
                ORDER BY pt.product_registration_number
                """;

        List<String> products = new ArrayList<>();

        try (var connection = databaseConnection.getConnection();
             var statement = connection.prepareStatement(sql)) {

            statement.setString(1, animalRegistrationNumber);

            try (var result = statement.executeQuery()) {
                while (result.next()) {
                    products.add(result.getString("product_registration_number"));
                }
            }
        }

        return products;
    }
}
