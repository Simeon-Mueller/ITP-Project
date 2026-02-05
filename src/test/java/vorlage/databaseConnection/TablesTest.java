package vorlage.databaseConnection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vorlage.DAO.CustomerDAO;
import vorlage.DAO.ReadingDAO;
import vorlage.model.Customer;
import vorlage.model.Reading;

import java.io.InputStream;
import java.sql.*;
import java.time.LocalDate;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TablesTest {
    MariaDbConnection mariaDbConnection = new MariaDbConnection();
    Connection con = null;
    CustomerDAO customerDAO;
    private ReadingDAO readingDAO;


    @BeforeEach
    void prepareTest() throws SQLException {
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
        customerDAO = new CustomerDAO(con);
        readingDAO = new ReadingDAO(con);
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
    void customer_insert_and_exists() throws SQLException {
        Customer c = new Customer();
        c.setFirstName("Max");
        c.setLastName("Mustermann");
        c.setBirthDate(LocalDate.of(1990, 1, 1));
        c.setGender(Customer.Gender.M);

        customerDAO.insert(c);

        assertNotNull(c.getId());
        assertTrue(customerDAO.exists(c.getId()));
    }



    @Test
    void findById_returns_customer() throws SQLException {
        Customer c = new Customer();
        c.setFirstName("Anna");
        c.setLastName("Musterfrau");
        c.setBirthDate(LocalDate.of(1985, 5, 20));
        c.setGender(Customer.Gender.W);

        customerDAO.insert(c);

        Customer fromDb = customerDAO.findById(c.getId());

        assertNotNull(fromDb);
        assertEquals("Anna", fromDb.getFirstName());
        assertEquals("Musterfrau", fromDb.getLastName());
        assertEquals(Customer.Gender.W, fromDb.getGender());
        System.out.println(fromDb.getId() + " " + fromDb.getFirstName() + " " + fromDb.getLastName() + " " + fromDb.getBirthDate());
    }

    @Test
    void customer_update_changes_values() throws SQLException {
        Customer c = new Customer();
        c.setFirstName("Alt");
        c.setLastName("Name");
        c.setGender(Customer.Gender.M);

        customerDAO.insert(c);

        c.setFirstName("Neu");
        c.setLastName("Geändert");
        c.setGender(Customer.Gender.D);

        customerDAO.update(c);

        Customer updated = customerDAO.findById(c.getId());

        assertEquals("Neu", updated.getFirstName());
        assertEquals("Geändert", updated.getLastName());
        assertEquals(Customer.Gender.D, updated.getGender());
    }

    @Test
    void delete_removes_customer() throws SQLException {
        Customer c = new Customer();
        c.setFirstName("Delete");
        c.setLastName("Me");
        c.setGender(Customer.Gender.M);

        customerDAO.insert(c);
        customerDAO.delete(c.getId());

        assertFalse(customerDAO.exists(c.getId()));
    }


    @Test
    void insert_creates_reading_and_customer() throws SQLException {
        Customer customer = createCustomer();

        Reading r = new Reading();
        r.setCustomer(customer);
        r.setDateOfReading(LocalDate.now());
        r.setMeterCount(123.45);
        r.setMeterId("M-001");
        r.setSubstitute(false);
        r.setKindOfMeter(Reading.KindOfMeter.STROM);
        r.setComment("Testwert");

        readingDAO.insert(r);

        assertNotNull(r.getId());
    }
    @Test
    void reading_insert_and_exists() throws SQLException {
        Customer c = createCustomer();


        Reading r = new Reading();
        r.setCustomer(c);
        r.setDateOfReading(LocalDate.now());
        r.setMeterCount(123.45);
        r.setMeterId("M-001");
        r.setSubstitute(false);
        r.setKindOfMeter(Reading.KindOfMeter.STROM);
        r.setComment("Testwert");


        readingDAO.insert(r);

        assertNotNull(r.getId());
        assertTrue(readingDAO.exists(r.getId()));
    }
    @Test
    void update_changes_reading() throws SQLException {
        Customer customer = createCustomer();

        Reading r = new Reading();
        r.setCustomer(customer);
        r.setDateOfReading(LocalDate.now());
        r.setMeterCount(10.0);
        r.setMeterId("ALT");
        r.setSubstitute(false);
        r.setKindOfMeter(Reading.KindOfMeter.WASSER);

        readingDAO.insert(r);

        r.setMeterCount(99.9);
        r.setMeterId("NEU");

        readingDAO.update(r);

        try (PreparedStatement ps =
                     con.prepareStatement("SELECT meter_count, meter_id FROM reading WHERE id = ?")) {
            ps.setString(1, r.getId().toString());
            ResultSet rs = ps.executeQuery();
            assertTrue(rs.next());
            assertEquals(99.9, rs.getDouble("meter_count"));
            assertEquals("NEU", rs.getString("meter_id"));
        }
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

    /*@Test
    void removeAllTables() throws SQLException {

        mariaDbConnection.removeAllTables();
        boolean rReading = doesTableExist("reading");
        boolean rCustomer = doesTableExist("customer");
        assertFalse(rReading);
        assertFalse(rCustomer);
    }*/


    @Test
    void closeConnection() throws SQLException {
        mariaDbConnection.closeConnection();
        con.close();
        con = null;
        assertNull(con);
    }

    /*@Test
    void getConnection() {
        mariaDbConnection.getConnection();
    }*/

    private boolean doesTableExist(String tablename) {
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

    private Customer createCustomer() throws SQLException {
        Customer c = new Customer();
        c.setFirstName("Test");
        c.setLastName("Customer");
        c.setGender(Customer.Gender.D);
        customerDAO.insert(c);
        return c;
    }
}