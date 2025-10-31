package vorlage.databaseConnection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TableCustomer implements IDatabaseConnection {
    Connection connection = null;

    @Override
    public void openConnection(String filename) {

    }

    @Override
    public void createAllTables() {

    }

    @Override
    public void removeAllTables() {

    }

    @Override
    public void truncateAllTables() {

    }

    @Override
    public void closeConnection() {

    }

    @Override
    public Connection getConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection("jdbc:mariadb://localhost:3306/dbhausverwaltung", "root", "root");
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return connection;
    }
}
