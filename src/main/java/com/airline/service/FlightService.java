package com.airline.service;

import com.airline.dao.FlightDAO;
import com.airline.model.Flight;

import java.util.List;

public class FlightService {
    private FlightDAO flightDAO = new FlightDAO();

    // 添加航班
    public boolean addFlight(Flight flight) {
        // 检查航班号是否已存在
        if (flightDAO.isFlightExists(flight.getFlightNumber())) {
            return false;
        }
        return flightDAO.addFlight(flight);
    }

    // 更新航班信息
    public boolean updateFlight(Flight flight) {
        return flightDAO.updateFlight(flight);
    }

    // 删除航班
    public boolean deleteFlight(int id) {
        return flightDAO.deleteFlight(id);
    }

    // 根据ID获取航班
    public Flight getFlightById(int id) {
        return flightDAO.getFlightById(id);
    }

    // 根据航班号获取航班
    public Flight getFlightByNumber(String flightNumber) {
        return flightDAO.getFlightByNumber(flightNumber);
    }

    // 获取所有航班
    public List<Flight> getAllFlights() {
        return flightDAO.getAllFlights();
    }

    // 搜索航班
    public List<Flight> searchFlights(String departureCity, String arrivalCity, String departureTime) {
        return flightDAO.searchFlights(departureCity, arrivalCity, departureTime);
    }

    // 减少航班可用座位
    public boolean decreaseAvailableSeats(int flightId) {
        return flightDAO.updateAvailableSeats(flightId, -1);
    }

    // 增加航班可用座位
    public boolean increaseAvailableSeats(int flightId) {
        return flightDAO.updateAvailableSeats(flightId, 1);
    }
}