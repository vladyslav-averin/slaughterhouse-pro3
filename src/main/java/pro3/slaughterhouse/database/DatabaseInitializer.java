package pro3.slaughterhouse.database;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DatabaseInitializer {

    private final DatabaseConnection databaseConnection;

    public DatabaseInitializer(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @PostConstruct
    public void initialize() throws IOException, SQLException {
        try (var connection = databaseConnection.getConnection();
             var statement = connection.createStatement()) {

            int version;

            try (var result = statement.executeQuery("PRAGMA user_version")) {
                result.next();
                version = result.getInt(1);
            }

            if (version == 1) {
                return;
            }

            if (version != 0) {
                throw new SQLException("Unsupported database version: " + version);
            }

            connection.setAutoCommit(false);

            try {
                executeScript(connection, "schema.sql");
                executeScript(connection, "seed.sql");
                statement.execute("PRAGMA user_version = 1");

                connection.commit();
            } catch (IOException | SQLException exception) {
                connection.rollback();
                throw exception;
            }
        }
    }

    private void executeScript(Connection connection, String fileName)
            throws IOException, SQLException {

        ClassPathResource resource = new ClassPathResource(fileName);

        try (var input = resource.getInputStream();
             var statement = connection.createStatement()) {

            String sql = new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
            );

            for (String command : sql.split(";")) {
                if (!command.isBlank()) {
                    statement.execute(command);
                }
            }
        }
    }
}
