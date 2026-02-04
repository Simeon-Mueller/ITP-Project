package vorlage;

import vorlage.server.Server;

import java.sql.SQLException;

public class Playground {
    public static void main(String[] args) {
        try {
            Server.startServer();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
