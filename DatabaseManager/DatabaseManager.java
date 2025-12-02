package DatabaseManager;

import java.sql.*;

public class DatabaseManager {

	
    private static final String URL  = "jdbc:mysql://localhost:3306/vcrts_db";
    private static final String USER = "root";
    private static final String PASS = "Nilufa+1995";

    public DatabaseManager() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public void testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("Connected to MySQL successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
