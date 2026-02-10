package vorlage.DAO;

import vorlage.model.Customer;
import vorlage.model.IReading;
import vorlage.model.Reading;

import java.sql.*;
import java.util.UUID;

public class ReadingDAO {

    // Connection Attribute
    private final Connection connection;
    // CustomerDAO Attribute
    private final CustomerDAO customerDAO;

    // ReadingDAO Constructor
    public ReadingDAO(Connection connection) {
        this.connection = connection;
        this.customerDAO = new CustomerDAO(connection);
    }

    // SQL Insert
    public void insert(Reading reading) throws SQLException {

        if (reading.getCustomer() == null) {
            throw new IllegalArgumentException("Reading ohne Customer ist nicht erlaubt");
        }

        Customer customer = (Customer) reading.getCustomer();

        if (!customerDAO.exists(customer.getId())) {
            customerDAO.insert(customer);
        }

        if (reading.getId() == null) {
            reading.setId(UUID.randomUUID());
        }

        String sql = """
                    INSERT INTO reading (
                        id, comment, date_of_reading, meter_count,
                        meter_id, substitute, kind_of_meter, customer_id
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, reading.getId().toString());
            ps.setString(2, reading.getComment());
            ps.setDate(3, Date.valueOf(reading.getDateOfReading()));
            ps.setDouble(4, reading.getMeterCount());
            ps.setString(5, reading.getMeterId());
            ps.setBoolean(6, reading.getSubstitute());
            ps.setString(7, reading.getKindOfMeter().name());
            ps.setString(8, customer.getId().toString());
            ps.executeUpdate();
        }
    }

    // SQL Read (by UUID)
    public Reading findById(UUID id) throws SQLException {
        String sql = "SELECT * FROM reading WHERE id = ?";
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
    public void update(Reading reading) throws SQLException {
        String sql = """
                    UPDATE reading SET comment = ?, date_of_reading = ?, meter_count = ?, meter_id = ?, substitute = ?, kind_of_meter = ?, customer_id = ?
                    WHERE id = ?
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, reading.getComment());
            ps.setDate(2, Date.valueOf(reading.getDateOfReading()));
            ps.setDouble(3, reading.getMeterCount());
            ps.setString(4, reading.getMeterId());
            ps.setBoolean(5, reading.getSubstitute());
            ps.setString(6, reading.getKindOfMeter().name());
            ps.setString(7, reading.getCustomer().getId().toString());
            ps.setString(8, reading.getId().toString());
            ps.executeUpdate();
        }
    }

    // Check if Exists
    public boolean exists(UUID id) throws SQLException {
        String sql = "SELECT 1 FROM reading WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            return ps.executeQuery().next();
        }
    }

    // SQL Delete
    public void delete(UUID id) throws SQLException {
        String sql = "DELETE FROM reading WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, id.toString());
            ps.executeUpdate();
        }
    }

    // Get Customer from Database Output
    private Reading map(ResultSet rs) throws SQLException {
        Reading r = new Reading();
        r.setId(UUID.fromString(rs.getString("id")));
        r.setComment(rs.getString("comment"));
        r.setDateOfReading(rs.getDate("date_of_reading").toLocalDate());
        r.setMeterCount(rs.getDouble("meter_count"));
        r.setMeterId(rs.getString("meter_id"));
        r.setSubstitute(rs.getBoolean("substitute"));
        r.setKindOfMeter(IReading.KindOfMeter.valueOf(rs.getString("kind_of_meter")));
        UUID customerID = UUID.fromString(rs.getString("customer_id"));
        r.setCustomer(customerDAO.findById(customerID));
        return r;
    }
}
