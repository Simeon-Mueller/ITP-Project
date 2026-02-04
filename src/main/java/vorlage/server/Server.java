package vorlage.server;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.javalin.Javalin;
import io.restassured.response.Response;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;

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
import java.util.Properties;
import java.util.UUID;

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

        app.post("/customers", ctx -> {
            Customer customer = ctx.bodyAsClass(Customer.class);

            if (customer == null) {
                ctx.status(400);
                return;
            }

            if (customer.getId() == null)
                customer.setId(UUID.randomUUID());

            customerDAO.insert(customer);
            ctx.status(201).json(customer);
        });
        app.post("/readings", ctx -> {
            Reading reading = ctx.bodyAsClass(Reading.class);

            if (reading == null) {
                ctx.status(400);
                return;
            }

            if (reading.getId() == null)
                reading.setId(UUID.randomUUID());

            readingDAO.insert(reading);
            ctx.status(201).json(reading);
        });
    }

    public static Response getHelloWorld() {
        return get("helloworld");
    }

    public static Response getHelloSomebody() {
        return given().pathParam("somebody", "FIAE").get("/hello/{somebody}");
    }
}
