package vorlage.databaseConnection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public interface IDatabaseConnection {

    // Interface to open Connection
	void openConnection(Properties properties) throws Exception;

    // Interface to create all tables inside the Database
	void createAllTables() throws Exception;

    // Interface to truncate all tables inside the Database
	void truncateAllTables() throws Exception;

    // Interface to remove all tables inside the Database
	void removeAllTables() throws Exception;

    // Interface to close Connection
	void closeConnection() throws Exception;

    // Interface to get Connection
	Connection getConnection() throws Exception;


}