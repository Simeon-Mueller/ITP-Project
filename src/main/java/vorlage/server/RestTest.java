package vorlage.server;

import java.sql.SQLException;

public class RestTest {
    public static void main(String[] args) {
        try {
            Server.startServer();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
       // Server.getHelloWorld().prettyPrint();
    }
}
