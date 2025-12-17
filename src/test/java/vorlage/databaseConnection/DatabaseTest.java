package vorlage.databaseConnection;

import vorlage.model.Customer;

import java.io.InputStream;
import java.util.Properties;
public class DatabaseTest {

/*
    public static void main(String[] args) {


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


        MariaDbConnection dbConnection = new MariaDbConnection();
        try {

            dbConnection.openConnection(properties);
            System.out.println("Connection successfully established!");


            dbConnection.createAllTables();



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
*/
}