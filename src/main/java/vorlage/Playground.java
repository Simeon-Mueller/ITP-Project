package vorlage;

import vorlage.databaseConnection.IDatabaseConnection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public abstract class Playground implements IDatabaseConnection {


    private Connection connection;



}
