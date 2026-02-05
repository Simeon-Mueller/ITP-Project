package vorlage.databaseConnection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vorlage.DAO.CustomerDAO;
import vorlage.databaseConnection.IDatabaseConnection;
import vorlage.databaseConnection.MariaDbConnection;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public abstract class Playground implements IDatabaseConnection {
    public static void main(String[] args) throws SQLException {MariaDbConnection mariaDbConnection = new MariaDbConnection();
        Properties properties = new Properties();
        try (InputStream inputStream = TablesTest.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (inputStream == null) {
                System.out.println("Property file not found!");
            }
            properties.load(inputStream);
        } catch (Exception e) {
            System.out.println("existiert");
            e.printStackTrace();

        }
        mariaDbConnection.openConnection(properties);

        Connection con = mariaDbConnection.getConnection();

        CustomerDAO customerDAO = new CustomerDAO(con);
        //customerDAO.findAll();
        System.out.println(customerDAO.findAll());
    }
/*

    MariaDbConnection mariaDbConnection = new MariaDbConnection();
    Connection con = null;

    @BeforeEach
    void prepareTest() throws SQLException {
        System.out.println("test2");
        Properties properties = new Properties();
        try (InputStream inputStream = TablesTest.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (inputStream == null) {
                System.out.println("Property file not found!");
            }
            properties.load(inputStream);
        } catch (Exception e) {
            System.out.println("existiert");
            e.printStackTrace();

        }
        mariaDbConnection.openConnection(properties);
        con = mariaDbConnection.getConnection();
    }

    @Test
    void openConnection() throws SQLException {

        Properties properties = new Properties();
        try (InputStream inputStream = TablesTest.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (inputStream == null) {
                System.out.println("existiert nicht");
                System.out.println("Property file not found!");
            }
            properties.load(inputStream);
        } catch (Exception e) {
            System.out.println("existiert");
            e.printStackTrace();

        }
        mariaDbConnection.openConnection(properties);
        con = mariaDbConnection.getConnection();

        assertNotNull(con);
    }

    @Test
    void createAllTables() throws SQLException {
        mariaDbConnection.createAllTables();

        assertTrue(doesTableExist("reading"));
        assertTrue(doesTableExist("customer"));
    }

    @Test
    void truncateAllTables() throws SQLException {
        mariaDbConnection.truncateAllTables();
        boolean rReading = doesTableExist("reading");
        boolean rCustomer = doesTableExist("customer");
        assertEquals(0, countRows("reading"));
        assertEquals(0, countRows("customer"));

        assertTrue(rReading);
        assertTrue(rCustomer);

    }

    @Test
    void removeAllTables() throws SQLException {

        mariaDbConnection.removeAllTables();
        boolean rReading = doesTableExist("reading");
        boolean rCustomer = doesTableExist("customer");
        //assertFalse(rReading);
        assertFalse(rCustomer);
    }

    @Test
    void closeConnection() throws SQLException {
        mariaDbConnection.closeConnection();
        con.close();
        con = null;
        assertNull(con);
    }

    @Test
    void getConnection() {
        mariaDbConnection.getConnection();
    }*/

/*    private boolean doesTableExist(String tablename) {
        System.out.println(tablename);
        try {
            con = DriverManager.getConnection("jdbc:mariadb://localhost:3306/hausverwaltung", "root", "root");
            DatabaseMetaData metaData = con.getMetaData();
            try (ResultSet tables = metaData.getTables(null, null, tablename, new String[]{"TABLE"})) {
                return tables.next();
            }
        } catch (SQLException e) {
            System.out.println("failed");
            return false;
            //   throw new RuntimeException(e);
        }
    }

    private int countRows(String table) throws SQLException {
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }


*/
}
