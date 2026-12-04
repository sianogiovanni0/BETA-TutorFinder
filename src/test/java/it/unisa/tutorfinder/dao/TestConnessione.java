package it.unisa.tutorfinder.dao;

import it.unisa.tutorfinder.model.dao.ConnectionPool;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnessione {
    public static void main(String[] args) {
        Connection con = null;
        try {
            System.out.println("Tentativo di connessione al database...");
            con = ConnectionPool.getConnection();

            if (con != null && !con.isClosed()) {
                System.out.println("SUCCESSO! Connessione stabilita con: " + con.getCatalog());
            }
        } catch (SQLException e) {
            System.err.println("ERRORE SQL: Controlla url, username, password o che MySQL sia avviato.");
            e.printStackTrace();
        } finally {
            ConnectionPool.releaseConnection(con);
            System.out.println("Connessione rilasciata nel pool.");
        }
    }
}