package vorlage.databaseConnection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class MariaDbConnection implements IDatabaseConnection {

    private Connection connection;

    @Override
    public IDatabaseConnection openConnection(Properties props) throws SQLException {
        String user = System.getProperty("user.name");
        System.out.println(user);
        System.out.println(props.getProperty(user + ".db.url"));
        connection = DriverManager.getConnection(
                props.getProperty(user + ".db.url"),
                props.getProperty(user + ".db.user"),
                props.getProperty(user + ".db.pw")
        );
        return this;
    }

    @Override
    public void createAllTables() throws SQLException {
        String customerTable = """
            CREATE TABLE IF NOT EXISTS customer (
                id CHAR(36) PRIMARY KEY,
                first_name VARCHAR(100) NOT NULL,
                last_name VARCHAR(100) NOT NULL,
                birth_date DATE,
                gender VARCHAR(1) NOT NULL
            );
        """;

        String readingTable = """
            CREATE TABLE IF NOT EXISTS reading (
                id CHAR(36) PRIMARY KEY,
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
        if (connection != null) {
            connection.close();
        }
    }

    public Connection getConnection() {
        return connection;
    }
}