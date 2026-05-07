package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection manager.
 * Connects to MS SQL Server using the MSSQL JDBC driver.
 */
public class DBConnection {

    private static final String URL      = "jdbc:sqlserver://localhost:1433;"
                                         + "databaseName=AcademicPortalDB;"
                                         + "encrypt=false;trustServerCertificate=true;";
    private static final String USER     = "sa";
    private static final String PASSWORD = "Besh0yF0mail;";

    private static Connection connection = null;

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connected to AcademicPortalDB.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MSSQL JDBC Driver not found: " + e.getMessage());
            }
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}
