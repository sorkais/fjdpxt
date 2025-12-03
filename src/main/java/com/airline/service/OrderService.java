package com.airline.service;

import com.airline.dao.OrderDAO;
import com.airline.model.Order;
import com.airline.model.Flight;

import java.util.List;

public class OrderService {
    private OrderDAO orderDAO = new OrderDAO();
    private FlightService flightService = new FlightService();

    // 创建订单
    public boolean createOrder(Order order) {
        // 检查航班是否有可用座位
        Flight flight = flightService.getFlightById(order.getFlightId());
        if (flight == null || flight.getAvailableSeats() <= 0) {
            return false;
        }

        // 先创建订单
        if (orderDAO.createOrder(order)) {
            // 成功后减少航班可用座位
            return flightService.decreaseAvailableSeats(order.getFlightId());
        }
        return false;
    }

    // 取消订单
    public boolean cancelOrder(int orderId) {
        // 获取订单信息
        Order order = orderDAO.getOrderById(orderId);
        if (order == null) {
            return false;
        }

        // 更新订单状态为取消
        if (orderDAO.updateOrderStatus(orderId, "Cancelled")) {
            // 恢复航班可用座位
            return flightService.increaseAvailableSeats(order.getFlightId());
        }
        return false;
    }

    // 根据ID获取订单
    public Order getOrderById(int id) {
        return orderDAO.getOrderById(id);
    }

    // 根据用户ID获取订单列表
    public List<Order> getOrdersByUserId(int userId) {
        return orderDAO.getOrdersByUserId(userId);
    }

    // 根据航班ID获取订单列表
    public List<Order> getOrdersByFlightId(int flightId) {
        return orderDAO.getOrdersByFlightId(flightId);
    }

    // 获取所有订单
    public List<Order> getAllOrders() {
        return orderDAO.getAllOrders();
    }
}