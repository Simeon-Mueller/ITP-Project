package vorlage.server;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.javalin.Javalin;
import io.restassured.response.Response;

import com.fasterxml.jackson.annotation.JsonProperty;
import vorlage.DAO.CustomerDAO;
import vorlage.DAO.ReadingDAO;
import vorlage.databaseConnection.MariaDbConnection;
import vorlage.model.Customer;
import vorlage.model.ICustomer;
import vorlage.model.Reading;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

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

        Customer test = new Customer(UUID.randomUUID(), "test", "test", ICustomer.Gender.D, LocalDate.now());
        customerDAO.insert(test);

        Javalin app = Javalin.create().start(8080);
        app.get("/helloworld", ctx -> {
            Customer c = customerDAO.findById(test.getId());
            ctx.json(c);
        });
//sends customers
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
//sends readings
        app.post("/readings", ctx -> {
            Reading reading;
            try {
                reading = ctx.bodyAsClass(Reading.class);

            } catch (Exception e) {
                ctx.status(400).result("Problem with reading/ invalid body" + e.getMessage());
                return;
            }
            if (reading == null) {
                ctx.status(400).result("Reading could not be created");
                return;
            }

            if (reading.getId() == null) {
                reading.setId(UUID.randomUUID());
            }
            if (reading.getCustomer() == null) {
                ctx.status(400).result("Reading does not exist");
            }
            if (reading.getCustomer().getId() == null) {
                reading.getCustomer().setId(UUID.randomUUID());
            }

            readingDAO.insert(reading);
            ctx.status(201).json(reading);
        });
//updates customers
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
        //updates readings
        app.put("/readings", ctx -> {
            try {
                Reading reading = ctx.bodyAsClass(Reading.class);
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
        //lists all customers
        app.get("/customers", ctx -> {
            ctx.status(200)
                    .contentType("application/json")
                    .json(customerDAO.findAll());
        });
        //lists all customers by UUID
        app.get("/customers/{uuid}", ctx -> {
            String uuidStr = ctx.pathParam("uuid");
            UUID uuid;

            try {
                uuid = UUID.fromString(uuidStr); // UUID validieren
            } catch (IllegalArgumentException e) {
                ctx.status(400).result("Invalid UUID format"); // ungültige UUID
                return;
            }

            try {
                Customer customer = customerDAO.findById(uuid);
                if (customer != null) {
                    ctx.status(200)
                            .contentType("application/json")
                            .json(customer); // Kunde gefunden
                } else {
                    ctx.status(404).result("Customer not found"); // Kunde nicht gefunden
                }
            } catch (SQLException e) {
                ctx.status(500).result("Database error: " + e.getMessage());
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
