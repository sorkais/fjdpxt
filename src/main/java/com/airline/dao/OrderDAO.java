package com.airline.dao;

import com.airline.model.Order;
import com.airline.model.User;
import com.airline.model.Flight;
import com.airline.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    // 创建订单
    public boolean createOrder(Order order) {
        String sql = "INSERT INTO orders (user_id, flight_id, seat_number, total_price, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, order.getUserId());
            pstmt.setInt(2, order.getFlightId());
            pstmt.setString(3, order.getSeatNumber());
            pstmt.setDouble(4, order.getTotalPrice());
            pstmt.setString(5, order.getStatus());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 根据ID获取订单
    public Order getOrderById(int id) {
        String sql = "SELECT o.*, u.username, u.full_name, u.email, " +
                "f.flight_number, f.airline, f.departure_city, f.arrival_city, " +
                "f.departure_time, f.arrival_time, f.price " +
                "FROM orders o " +
                "JOIN users u ON o.user_id = u.id " +
                "JOIN flights f ON o.flight_id = f.id " +
                "WHERE o.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToOrder(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 根据用户ID获取订单列表
    public List<Order> getOrdersByUserId(int userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.username, u.full_name, u.email, " +
                "f.flight_number, f.airline, f.departure_city, f.arrival_city, " +
                "f.departure_time, f.arrival_time, f.price " +
                "FROM orders o " +
                "JOIN users u ON o.user_id = u.id " +
                "JOIN flights f ON o.flight_id = f.id " +
                "WHERE o.user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    // 获取所有订单
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.username, u.full_name, u.email, " +
                "f.flight_number, f.airline, f.departure_city, f.arrival_city, " +
                "f.departure_time, f.arrival_time, f.price " +
                "FROM orders o " +
                "JOIN users u ON o.user_id = u.id " +
                "JOIN flights f ON o.flight_id = f.id";
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    // 更新订单状态
    public boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, orderId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 删除订单
    public boolean deleteOrder(int orderId) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 根据航班ID获取订单列表
    public List<Order> getOrdersByFlightId(int flightId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.username, u.full_name, u.email, " +
                "f.flight_number, f.airline, f.departure_city, f.arrival_city, " +
                "f.departure_time, f.arrival_time, f.price " +
                "FROM orders o " +
                "JOIN users u ON o.user_id = u.id " +
                "JOIN flights f ON o.flight_id = f.id " +
                "WHERE o.flight_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, flightId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                orders.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    // 将结果集映射为Order对象
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setFlightId(rs.getInt("flight_id"));
        order.setSeatNumber(rs.getString("seat_number"));
        order.setTotalPrice(rs.getDouble("total_price"));
        order.setStatus(rs.getString("status"));
        order.setOrderDate(rs.getString("order_date"));

        // 映射用户信息
        User user = new User();
        user.setId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setFullName(rs.getString("full_name"));
        order.setUser(user);

        // 映射航班信息
        Flight flight = new Flight();
        flight.setId(rs.getInt("flight_id"));
        flight.setFlightNumber(rs.getString("flight_number"));
        flight.setAirline(rs.getString("airline"));
        flight.setDepartureCity(rs.getString("departure_city"));
        flight.setArrivalCity(rs.getString("arrival_city"));
        flight.setDepartureTime(rs.getString("departure_time"));
        flight.setArrivalTime(rs.getString("arrival_time"));
        flight.setPrice(rs.getDouble("price"));
        order.setFlight(flight);

        return order;
    }
}