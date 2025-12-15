package vorlage.DAO;

import vorlage.databaseConnection.IDatabaseConnection;

import java.sql.*;
import java.util.Properties;

public class CustomerDAO implements IDatabaseConnection {    private Connection connection;

    @Override
    public IDatabaseConnection openConnection(Properties props) throws SQLException {
        connection = DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.pw")
        );
        return this;
    }

    @Override
    public void createAllTables() throws SQLException {
        String customerTable = """
            CREATE TABLE IF NOT EXISTS customer (
              id INT AUTO_INCREMENT PRIMARY KEY,
              firstName VARCHAR(50),
              lastName VARCHAR(50),
              gender VARCHAR(5),
              birthDate DATE
            );
            """;

        String readingTable = """
            CREATE TABLE IF NOT EXISTS reading (
              id INT AUTO_INCREMENT PRIMARY KEY,
              comment TEXT,
              dateOfReading DATE,
              meterCount DOUBLE,
              meterId VARCHAR(50),
              substitute BOOLEAN,
              kindOfMeter VARCHAR(20),
              customer_id INT,
              FOREIGN KEY (customer_id) REFERENCES customer(id)
                ON DELETE SET NULL
            );
            """;

        try (Statement st = connection.createStatement()) {
            st.execute(customerTable);
            st.execute(readingTable);
        }
    }

    @Override
    public void truncateAllTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("DELETE FROM reading");
            st.execute("DELETE FROM customer");
        }
    }

    @Override
    public void removeAllTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("DROP TABLE IF EXISTS reading");
            st.execute("DROP TABLE IF EXISTS customer");
        }
    }

    @Override
    public void closeConnection() throws SQLException {
        if (connection != null) connection.close();
    }

    public Connection getConnection() {
        return connection;
    }

}
