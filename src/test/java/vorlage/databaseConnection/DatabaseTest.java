package vorlage.databaseConnection;
import vorlage.databaseConnection.MariaDbConnection;
import vorlage.databaseConnection.IDatabaseConnection;

import java.io.InputStream;
import java.util.Properties;
import java.sql.SQLException;
public class DatabaseTest {

    public static void main(String[] args) {
        // Properties-Datei laden
        Properties properties = new Properties();
        try (InputStream inputStream = DatabaseTest.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (inputStream == null) {
                System.out.println("Property file not found!");
                return;
            }
            properties.load(inputStream);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // Verbindung zu MariaDB öffnen
        IDatabaseConnection dbConnection = new MariaDbConnection();
        try {
            // Verbindung öffnen
            dbConnection.openConnection(properties);
            System.out.println("Connection successfully established!");

            // Optional: Tabellen erstellen
            dbConnection.createAllTables();

            // ... hier könnten CRUD-Operationen folgen

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                // Verbindung schließen
                dbConnection.closeConnection();
                System.out.println("Connection closed.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}