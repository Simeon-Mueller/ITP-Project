package vorlage.databaseConnection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public interface IDatabaseConnection {

	void openConnection(Properties properties) throws Exception;

	void createAllTables() throws Exception;

	void truncateAllTables() throws Exception;

	void removeAllTables() throws Exception;

	void closeConnection() throws Exception;
	Connection getConnection() throws Exception;


}