package vorlage.DAO;

import io.javalin.Javalin;
import vorlage.databaseConnection.MariaDbConnection;
import vorlage.model.Customer;
import vorlage.server.Server;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Properties;

public class Playground {
    public static void main(String[] args) throws SQLException {
        Properties properties = new Properties();
        try (InputStream in = Server.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in == null) throw new IllegalArgumentException("file could not load");
            properties.load(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        MariaDbConnection connection = new MariaDbConnection();
        connection.openConnection(properties);
        CustomerDAO customerDAO = new CustomerDAO(connection.getConnection());
        ReadingDAO readingDAO = new ReadingDAO(connection.getConnection());
    }
}
