package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // static String URL = System.getenv("JDBC_URL");
    static String URL = "jdbc:postgresql://localhost:5432/mini_football_db";
    static String USERNAME = "mini_football_db_manager";
    static String PASSWORD = "123456";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

     static void main(String[] args) {
        Connection connection = null;
        try {
            connection = getConnection();
            System.out.println("CONNECTED TO DATABASE");

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}