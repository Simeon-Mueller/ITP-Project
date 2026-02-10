package vorlage.databaseConnection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class MariaDbConnection implements IDatabaseConnection {

    // Connection Attribute
    private Connection connection;

    // Method to open Connection
    @Override
    public void openConnection(Properties props) throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return;
        }
        connection = DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.pw")
        );
    }

    // Method to create all tables inside the Database
    @Override
    public void createAllTables() throws SQLException {
        String customerTable = """
            CREATE TABLE IF NOT EXISTS customer (
                id VARCHAR(36) PRIMARY KEY,
                first_name VARCHAR(100) NOT NULL,
                last_name VARCHAR(100) NOT NULL,
                birth_date DATE,
                gender VARCHAR(1) NOT NULL
            );
        """;

        String readingTable = """
            CREATE TABLE IF NOT EXISTS reading (
                id VARCHAR(36) PRIMARY KEY,
                comment VARCHAR(255),
                date_of_reading DATE NOT NULL,
                meter_count DOUBLE NOT NULL,
                meter_id VARCHAR(100) NOT NULL,
                substitute BOOLEAN NOT NULL,
                kind_of_meter VARCHAR(20) NOT NULL,
                customer_id CHAR(36),
                CONSTRAINT fk_reading_customer
                    FOREIGN KEY (customer_id)
                    REFERENCES customer(id)
                    ON DELETE SET NULL
                    ON UPDATE CASCADE
            );
        """;

        try (Statement st = connection.createStatement()) {
            st.execute(customerTable);
            st.execute(readingTable);
        }
    }

    // Method to truncate all tables inside the Database
    @Override
    public void truncateAllTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("DELETE FROM reading");
            st.execute("DELETE FROM customer");
        }
    }

    // Method to remove all tables inside the Database
    @Override
    public void removeAllTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("DROP TABLE IF EXISTS reading");
            st.execute("DROP TABLE IF EXISTS customer");
        }
    }

    // Method to close Connection
    @Override
    public void closeConnection() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }

    // Getter for connection
    public Connection getConnection() {
        return connection;
    }
}