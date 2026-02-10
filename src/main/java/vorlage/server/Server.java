package vorlage.server;

import io.javalin.Javalin;
import io.restassured.response.Response;

import vorlage.DAO.CustomerDAO;
import vorlage.DAO.ReadingDAO;
import vorlage.databaseConnection.MariaDbConnection;
import vorlage.model.Customer;
import vorlage.model.ICustomer;
import vorlage.model.Reading;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Date;
import java.sql.SQLException;
import java.util.Properties;
import java.util.UUID;
import io.javalin.Javalin;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import static io.restassured.RestAssured.*;

public class Server {

    public static void startServer() throws SQLException {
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
        Javalin app = Javalin.create().start(8080);
/*
        Customer test = new Customer(UUID.randomUUID(), "test", "test", ICustomer.Gender.D, LocalDate.now());
        customerDAO.insert(test);


        app.get("/helloworld", ctx -> {
            Customer c = customerDAO.findById(test.getId());
            ctx.json(c);
        });*/

        sendCustomer(app, customerDAO);

        sendReadings(app, customerDAO, readingDAO);

        updateCustomer(app, customerDAO);

        updateReading(app, readingDAO);

        listCustomers(app, customerDAO);

        listCustomersByUUID(app, customerDAO);

        listReadingsByUUID(app, readingDAO);

        deleteTables(app, connection);

        deleteReadingByUUID(app, readingDAO);

        deleteCustomerByUUID(app, customerDAO, readingDAO);

        getReadingsWithSelection(app, connection);

    }

    private static void getReadingsWithSelection(Javalin app, MariaDbConnection connection) {
        app.get("/readings", ctx -> {

            // 1. Pflichtparameter customer
            String customerParam = ctx.queryParam("customer");
            if (customerParam == null) {
                ctx.status(400).json(Map.of("error", "Parameter 'customer' fehlt"));
                return;
            }

            UUID customerId;
            try {
                customerId = UUID.fromString(customerParam);
            } catch (IllegalArgumentException e) {
                ctx.status(400).json(Map.of("error", "Ungültige UUID für 'customer'"));
                return;
            }

            // 2. optionale Parameter
            String startParam = ctx.queryParam("start");
            String endParam = ctx.queryParam("end");
            String kindOfMeter = ctx.queryParam("kindOfMeter");

            LocalDate startDate = null;
            LocalDate endDate = LocalDate.now(); // Default: heute

            try {
                if (startParam != null) startDate = LocalDate.parse(startParam);
                if (endParam != null) endDate = LocalDate.parse(endParam);
            } catch (DateTimeParseException e) {
                ctx.status(400).json(Map.of(
                        "error", "Datum muss im Format yyyy-MM-dd übergeben werden"
                ));
                return;
            }

            if (startDate != null && startDate.isAfter(endDate)) {
                ctx.status(400).json(Map.of(
                        "error", "start darf nicht nach end liegen"
                ));
                return;
            }

            // 3. SQL-Abfrage
            String sql = """
                SELECT id, comment, date_of_reading, meter_count, meter_id, substitute, kind_of_meter, customer_id
                FROM reading
                WHERE customer_id = ?
                  AND (? IS NULL OR date_of_reading >= ?)
                  AND date_of_reading <= ?
                  AND (? IS NULL OR kind_of_meter = ?)
                ORDER BY date_of_reading
            """;

            List<Map<String, Object>> readings = new ArrayList<>();

            try (PreparedStatement ps = connection.getConnection().prepareStatement(sql)) {
                ps.setString(1, customerId.toString());
                ps.setDate(2, startDate == null ? null : Date.valueOf(startDate));
                ps.setDate(3, startDate == null ? null : Date.valueOf(startDate));
                ps.setDate(4, Date.valueOf(endDate));
                ps.setString(5, kindOfMeter);
                ps.setString(6, kindOfMeter);

                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Map<String, Object> reading = new HashMap<>();
                    reading.put("id", rs.getString("id"));
                    reading.put("comment", rs.getString("comment"));
                    reading.put("dateOfReading", rs.getDate("date_of_reading").toString());
                    reading.put("meterCount", rs.getBigDecimal("meter_count"));
                    reading.put("meterId", rs.getString("meter_id"));
                    reading.put("substitute", rs.getBoolean("substitute"));
                    reading.put("kindOfMeter", rs.getString("kind_of_meter"));
                    reading.put("customerId", rs.getString("customer_id"));
                    readings.add(reading);
                }
            } catch (SQLException e) {
                ctx.status(500).json(Map.of("error", "Datenbankfehler: " + e.getMessage()));
                return;
            }

            ctx.status(200).json(readings);
        });
    }

    private static void deleteCustomerByUUID(Javalin app, CustomerDAO customerDAO, ReadingDAO readingDAO) {
        app.delete("/customers/{uuid}", ctx -> {
            String uuidStr = ctx.pathParam("uuid");
            UUID uuid;

            try {
                uuid = UUID.fromString(uuidStr);
            } catch (IllegalArgumentException e) {
                ctx.status(400).result("Invalid UUID format");
                return;
            }

            try {
                Customer customer = customerDAO.findById(uuid);
                if (customer != null) {
                    readingDAO.delete(uuid);
                } else {
                    ctx.status(404).result("Reading not found");
                }
            } catch (SQLException e) {
                ctx.status(500).result("Database error: " + e.getMessage());
            }
        });
    }

    private static void deleteReadingByUUID(Javalin app, ReadingDAO readingDAO) {
        app.delete("/readings/{uuid}", ctx -> {
            String uuidStr = ctx.pathParam("uuid");
            UUID uuid;

            try {
                uuid = UUID.fromString(uuidStr);
            } catch (IllegalArgumentException e) {
                ctx.status(400).result("Invalid UUID format");
                return;
            }

            try {
                Reading reading = readingDAO.findById(uuid);
                if (reading != null) {
                    readingDAO.delete(uuid);
                } else {
                    ctx.status(404).result("Reading not found");
                }
            } catch (SQLException e) {
                ctx.status(500).result("Database error: " + e.getMessage());
            }
        });
    }

    private static void deleteTables(Javalin app, MariaDbConnection connection) {
        app.delete("/setupDB", ctx -> {
            connection.removeAllTables();
            System.out.println("Tables where deleted");
            connection.createAllTables();
            System.out.println("Tables where created");

        });
    }

    private static void listReadingsByUUID(Javalin app, ReadingDAO readingDAO) {
        app.get("/readings/{uuid}", ctx -> {
            String uuidStr = ctx.pathParam("uuid");
            UUID uuid;

            try {
                uuid = UUID.fromString(uuidStr);
            } catch (IllegalArgumentException e) {
                ctx.status(400).result("Invalid UUID format");
                return;
            }

            try {
                Reading reading = readingDAO.findById(uuid);
                if (reading != null) {
                    ctx.status(200)
                            .contentType("application/json")
                            .json(reading);
                } else {
                    ctx.status(404).result("Reading not found");
                }
            } catch (SQLException e) {
                ctx.status(500).result("Database error: " + e.getMessage());
            }
        });
    }

    private static void listCustomersByUUID(Javalin app, CustomerDAO customerDAO) {
        app.get("/customers/{uuid}", ctx -> {
            String uuidStr = ctx.pathParam("uuid");
            UUID uuid;

            try {
                uuid = UUID.fromString(uuidStr);
            } catch (IllegalArgumentException e) {
                ctx.status(400).result("Invalid UUID format");
                return;
            }

            try {
                Customer customer = customerDAO.findById(uuid);
                if (customer != null) {
                    ctx.status(200)
                            .contentType("application/json")
                            .json(customer);
                } else {
                    ctx.status(404).result("Customer not found");
                }
            } catch (SQLException e) {
                ctx.status(500).result("Database error: " + e.getMessage());
            }
        });
    }

    private static void listCustomers(Javalin app, CustomerDAO customerDAO) {
        app.get("/customers", ctx -> {
            ctx.status(200)
                    .contentType("application/json")
                    .json(customerDAO.findAll());
        });
    }

    private static void updateReading(Javalin app, ReadingDAO readingDAO) {
        app.put("/readings", ctx -> {

            try {
                Reading reading = ctx.bodyAsClass(Reading.class);
                if (reading.getId() == null) {
                    ctx.status(400).result("id is null");
                    return;
                }
                //nicht in der aufgabenstellung, von mir als sinvoll erachtet
                if (readingDAO.exists(reading.getId()) == false) {
                    ctx.status(404)
                            .contentType("text/plain")
                            .result("Reading not found");
                    return;
                }
                readingDAO.update(reading);
                ctx.status(200)
                        .contentType("text/plain")
                        .result("Reading updated successfully");
            } catch (Exception e) {
                ctx.status(400)
                        .contentType("text/plain")
                        .result("Bad request");
            }


        });
    }

    private static void updateCustomer(Javalin app, CustomerDAO customerDAO) {
        app.put("/customers", ctx -> {

            try {
                Customer customer = ctx.bodyAsClass(Customer.class);
                if (customer.getId() == null) {
                    ctx.status(400).result("id is null");
                    return;
                }


                if (customerDAO.exists(customer.getId()) == false) {
                    ctx.status(404)
                            .contentType("text/plain")
                            .result("Customer not found");
                    return;
                }
                customerDAO.update(customer);
                ctx.status(200)
                        .contentType("text/plain")
                        .result("Customer updated successfully");
            } catch (Exception e) {
                ctx.status(400)
                        .contentType("text/plain")
                        .result("Bad request");
            }


        });
    }

    private static void sendReadings(Javalin app, CustomerDAO customerDAO, ReadingDAO readingDAO) {
        app.post("/readings", ctx -> {
            Reading reading;

            try {
                reading = ctx.bodyAsClass(Reading.class);
            } catch (Exception e) {
                ctx.status(400).result("Invalid JSON body: " + e.getMessage());
                return;
            }

            if (reading == null) {
                ctx.status(400).result("Reading could not be created");
                return;
            }

            if (reading.getId() == null) {
                reading.setId(UUID.randomUUID());
            }
            Customer customer = reading.getCustomer();

            if (customer == null) {
                customer = new Customer();
                customer.setId(UUID.randomUUID());
                customer.setFirstName("N/A");
                customer.setLastName("N/A");
                customer.setGender(ICustomer.Gender.U);
                reading.setCustomer(customer);
                customerDAO.insert(customer);

            } else {
                if (customer.getId() == null) {
                    customer.setId(UUID.randomUUID());
                    customerDAO.insert(customer);
                } else if (!customerDAO.exists(customer.getId())) {
                    customerDAO.insert(customer);

                }
            }
            readingDAO.insert(reading);
            ctx.status(201).json(reading);
        });
    }

    private static void sendCustomer(Javalin app, CustomerDAO customerDAO) {
        app.post("/customers", ctx -> {
            Customer customer;

            try {
                customer = ctx.bodyAsClass(Customer.class);
                if (customer.getId() == null) {
                    customer.setId(UUID.randomUUID());
                }

                customerDAO.insert(customer);
                ctx.status(201).json(customer);
            } catch (Exception e) {
                ctx.status(400).result("Customer does not exist");
            }


        });
    }

    public static Response getHelloWorld() {
        return get("helloworld");
    }

    public static Response getHelloSomebody() {
        return given().pathParam("somebody", "FIAE").get("/hello/{somebody}");
    }
}
