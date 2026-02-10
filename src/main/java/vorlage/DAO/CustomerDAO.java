package vorlage.DAO;

import vorlage.model.Customer;
import vorlage.model.ICustomer;

import java.io.BufferedReader;
import java.io.Reader;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CustomerDAO {

    // Connection Attribute
    private final Connection connection;

    // CustomerDAO Constructor
    public CustomerDAO(Connection connection) {
        this.connection = connection;
    }

    // SQL Insert
    public void insert(Customer customer) throws SQLException {
        if (customer.getId() == null) {
            customer.setId(UUID.randomUUID());
        }

        String sql = """
                    INSERT INTO customer (id, first_name, last_name, birth_date, gender)
                    VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, customer.getId().toString());
            ps.setString(2, customer.getFirstName());
            ps.setString(3, customer.getLastName());
            ps.setDate(4, customer.getBirthDate() == null
                    ? null
                    : Date.valueOf(customer.getBirthDate()));
            ps.setString(5, customer.getGender().name());
            ps.executeUpdate();
        }
    }

    // Check if Exists
    public boolean exists(UUID id) throws SQLException {
        String sql = "SELECT 1 FROM customer WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            return ps.executeQuery().next();
        }
    }

    // SQL Read (by UUID)
    public Customer findById(UUID id) throws SQLException {
        String sql = "SELECT * FROM customer WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
        }
        return null;
    }

    // SQL Update
    public void update(Customer customer) throws SQLException {
        String sql = """
                    UPDATE customer SET first_name = ?, last_name = ?, birth_date = ?, gender = ?
                    WHERE id = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setDate(3, customer.getBirthDate() == null ? null : Date.valueOf(customer.getBirthDate()));
            ps.setString(4, customer.getGender().name());
            ps.setString(5, customer.getId().toString());
            ps.executeUpdate();
        }
    }

    // SQL Delete
    public void delete(UUID id) throws SQLException {
        String sql = "DELETE FROM customer WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            ps.executeUpdate();
        }
    }

    // SQL Read (All)
    public List<Customer> findAll() {
        List<Customer> customers = new ArrayList<>();

        String sql = """
                SELECT id, first_name, last_name, birth_date, gender
                FROM hausverwaltung.customer
                """;

        try (
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Customer customer = new Customer();

                customer.setId(UUID.fromString(rs.getString("id")));
                customer.setFirstName(rs.getString("first_name"));
                customer.setLastName(rs.getString("last_name"));
                Date birthDate = rs.getDate("birth_date");
                if (birthDate != null) {
                    customer.setBirthDate(birthDate.toLocalDate());
                }
                customer.setGender(ICustomer.Gender.valueOf(rs.getString("gender")));

                customers.add(customer);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching customers", e);
        }

        return customers;
    }

    // Get Customer from Database Output
    private Customer map(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setId(UUID.fromString(rs.getString("id")));
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        Date bd = rs.getDate("birth_date");
        c.setBirthDate(bd == null ? null : bd.toLocalDate());
        c.setGender(Customer.Gender.valueOf(rs.getString("gender")));
        return c;
    }

    // Import content from .csv File into the Database
    public int importFromCsv(Reader reader) throws SQLException {
        String sql = """
                    INSERT INTO customer (id, first_name, last_name, birth_date, gender)
                    VALUES (?, ?, ?, ?, ?)
                    ON CONFLICT (id) DO NOTHING
                """;

        int imported = 0;

        try (
                BufferedReader br = new BufferedReader(reader);
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {
            connection.setAutoCommit(false);

            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                // skip header
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                String[] cols = line.split(",");

                UUID id = cols[0].isBlank()
                        ? UUID.randomUUID()
                        : UUID.fromString(cols[0]);

                ps.setString(1, id.toString());
                ps.setString(2, cols[1]);
                ps.setString(3, cols[2]);

                if (cols[3].isBlank()) {
                    ps.setNull(4, Types.DATE);
                } else {
                    ps.setDate(4, Date.valueOf(LocalDate.parse(cols[3])));
                }

                ps.setString(5, cols[4]);
                ps.addBatch();
                imported++;
            }

            ps.executeBatch();
            connection.commit();
        } catch (Exception e) {
            connection.rollback();
            throw new SQLException("CSV import failed", e);
        } finally {
            connection.setAutoCommit(true);
        }

        return imported;
    }
}
