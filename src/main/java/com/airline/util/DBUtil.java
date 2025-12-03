package com.airline.util;

import java.sql.*;

public class DBUtil {
    private static final String DB_URL = "jdbc:sqlite:airline_reservation.db";
    private static Connection connection = null;

    static {
        initializeDatabase();
    }

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    private static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            // 创建用户表
            String createUsersTable = "" +
                    "CREATE TABLE IF NOT EXISTS users (" +
                    "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "    username TEXT NOT NULL UNIQUE," +
                    "    password TEXT NOT NULL," +
                    "    email TEXT NOT NULL UNIQUE," +
                    "    full_name TEXT NOT NULL," +
                    "    is_admin INTEGER NOT NULL DEFAULT 0," +
                    "    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.execute(createUsersTable);

            // 创建航班表
            String createFlightsTable = "" +
                    "CREATE TABLE IF NOT EXISTS flights (" +
                    "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "    flight_number TEXT NOT NULL UNIQUE," +
                    "    airline TEXT NOT NULL," +
                    "    departure_city TEXT NOT NULL," +
                    "    arrival_city TEXT NOT NULL," +
                    "    departure_time TEXT NOT NULL," +
                    "    arrival_time TEXT NOT NULL," +
                    "    price REAL NOT NULL," +
                    "    total_seats INTEGER NOT NULL," +
                    "    available_seats INTEGER NOT NULL," +
                    "    status TEXT NOT NULL DEFAULT 'Available'," +
                    "    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.execute(createFlightsTable);

            // 创建订单表
            String createOrdersTable = "" +
                    "CREATE TABLE IF NOT EXISTS orders (" +
                    "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "    user_id INTEGER NOT NULL," +
                    "    flight_id INTEGER NOT NULL," +
                    "    seat_number TEXT NOT NULL," +
                    "    total_price REAL NOT NULL," +
                    "    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "    status TEXT NOT NULL DEFAULT 'Confirmed'," +
                    "    FOREIGN KEY (user_id) REFERENCES users(id)," +
                    "    FOREIGN KEY (flight_id) REFERENCES flights(id)" +
                    ")";
            stmt.execute(createOrdersTable);

            // 添加默认管理员
            String checkAdmin = "SELECT COUNT(*) FROM users WHERE is_admin = 1";
            ResultSet rs = stmt.executeQuery(checkAdmin);
            if (rs.next() && rs.getInt(1) == 0) {
                String addAdmin = "INSERT INTO users (username, password, email, full_name, is_admin) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(addAdmin)) {
                    pstmt.setString(1, "admin");
                    pstmt.setString(2, "admin123");
                    pstmt.setString(3, "admin@airline.com");
                    pstmt.setString(4, "系统管理员");
                    pstmt.setInt(5, 1);
                    pstmt.executeUpdate();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void closeStatement(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}