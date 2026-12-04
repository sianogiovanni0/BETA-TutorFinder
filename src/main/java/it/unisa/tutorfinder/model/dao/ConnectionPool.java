package it.unisa.tutorfinder.model.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import java.util.Properties;

public class ConnectionPool {

    private static List<Connection> freeDbConnections;
    private static String url;
    private static String username;
    private static String password;

    static {
        freeDbConnections = new LinkedList<>();
        try (InputStream input = ConnectionPool.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("File db.properties non trovato in src/main/resources!");
            }
            Properties prop = new Properties();
            prop.load(input);
            url = prop.getProperty("db.url");
            username = prop.getProperty("db.username");
            password = prop.getProperty("db.password");

            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Errore inizializzazione ConnectionPool: " + e.getMessage());
        }
    }

    private ConnectionPool() {}

    /**
     * Crea una nuova connessione fisica al database.
     */
    private static synchronized Connection createDBConnection() throws SQLException {
        Connection newConnection = DriverManager.getConnection(url, username, password);
        newConnection.setAutoCommit(true);
        return newConnection;
    }

    /**
     * Restituisce una connessione disponibile dal pool o ne crea una nuova se il pool è vuoto.
     */
    public static synchronized Connection getConnection() throws SQLException {
        Connection connection;

        if (!freeDbConnections.isEmpty()) {
            // Estrae la prima connessione libera
            connection = freeDbConnections.remove(0);

            try {
                // Verifica che la connessione non sia scaduta o chiusa dal server MySQL (timeout)
                if (connection.isClosed() || !connection.isValid(2)) {
                    connection = getConnection();
                }
            } catch (SQLException e) {
                connection = getConnection();
            }
        } else {
            // Se non ci sono connessioni libere, ne crea una nuova
            connection = createDBConnection();
        }

        return connection;
    }

    /**
     * Rilascia la connessione rimettendola nel pool per un futuro riutilizzo.
     */
    public static synchronized void releaseConnection(Connection connection) {
        if (connection != null) {
            freeDbConnections.add(connection);
        }
    }
}