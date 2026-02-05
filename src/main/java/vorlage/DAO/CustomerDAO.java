package vorlage.DAO;

import vorlage.model.Customer;
import vorlage.model.ICustomer;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CustomerDAO {

    private final Connection connection;

    public CustomerDAO(Connection connection) {
        this.connection = connection;
    }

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

    public boolean exists(UUID id) throws SQLException {
        String sql = "SELECT 1 FROM customer WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            return ps.executeQuery().next();
        }
    }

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

    public void delete(UUID id) throws SQLException {
        String sql = "DELETE FROM customer WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            ps.executeUpdate();
        }
    }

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
}
