package com.airline.gui;

import com.airline.model.Flight;
import com.airline.model.Order;
import com.airline.model.User;
import com.airline.service.FlightService;
import com.airline.service.OrderService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class UserMainFrame extends JFrame {
    private User currentUser;
    private FlightService flightService;
    private OrderService orderService;
    private JPanel mainContentPanel;
    private JTable flightTable;
    private JTable orderTable;
    private DefaultTableModel flightTableModel;
    private DefaultTableModel orderTableModel;

    // 航班查询条件
    private JTextField departureCityField;
    private JTextField arrivalCityField;
    private JTextField departureTimeField;

    public UserMainFrame(User user) {
        this.currentUser = user;
        this.flightService = new FlightService();
        this.orderService = new OrderService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("飞机订票系统 - 用户中心");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(51, 51, 102));

        // 航班菜单
        JMenu flightMenu = new JMenu("航班");
        flightMenu.setForeground(Color.WHITE);
        flightMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JMenuItem searchFlightItem = new JMenuItem("查询航班");
        searchFlightItem.addActionListener(e -> showFlightSearchPanel());
        flightMenu.add(searchFlightItem);

        // 订单菜单
        JMenu orderMenu = new JMenu("订单");
        orderMenu.setForeground(Color.WHITE);
        orderMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JMenuItem myOrdersItem = new JMenuItem("我的订单");
        myOrdersItem.addActionListener(e -> showMyOrdersPanel());
        orderMenu.add(myOrdersItem);

        // 用户菜单
        JMenu userMenu = new JMenu("用户");
        userMenu.setForeground(Color.WHITE);
        userMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JMenuItem profileItem = new JMenuItem("个人信息");
        profileItem.addActionListener(e -> showProfilePanel());
        userMenu.add(profileItem);

        JMenuItem logoutItem = new JMenuItem("退出登录");
        logoutItem.addActionListener(e -> logout());
        userMenu.add(logoutItem);

        menuBar.add(flightMenu);
        menuBar.add(orderMenu);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(userMenu);

        setJMenuBar(menuBar);

        // 主内容面板
        mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new CardLayout());
        add(mainContentPanel, BorderLayout.CENTER);

        // 创建各个功能面板
        createFlightSearchPanel();
        createMyOrdersPanel();
        createProfilePanel();

        // 默认显示航班查询面板
        showFlightSearchPanel();
    }

    // 创建航班查询面板
    private void createFlightSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 245, 245));

        // 查询条件面板
        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 出发城市
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        searchPanel.add(new JLabel("出发城市:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        departureCityField = new JTextField(15);
        searchPanel.add(departureCityField, gbc);

        // 到达城市
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        searchPanel.add(new JLabel("到达城市:"), gbc);

        gbc.gridx = 3;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        arrivalCityField = new JTextField(15);
        searchPanel.add(arrivalCityField, gbc);

        // 出发时间
        gbc.gridx = 4;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        searchPanel.add(new JLabel("出发时间:"), gbc);

        gbc.gridx = 5;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        departureTimeField = new JTextField(15);
        departureTimeField.setToolTipText("格式：YYYY-MM-DD");
        searchPanel.add(departureTimeField, gbc);

        // 查询按钮
        gbc.gridx = 6;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton searchButton = new JButton("查询航班");
        searchButton.setBackground(new Color(51, 51, 102));
        searchButton.setForeground(Color.WHITE);
        searchButton.addActionListener(e -> searchFlights());
        searchPanel.add(searchButton, gbc);

        panel.add(searchPanel, BorderLayout.NORTH);

        // 航班列表表格
        String[] flightColumnNames = {"航班号", "航空公司", "出发城市", "到达城市", "出发时间", "到达时间", "价格", "可用座位", "状态"};
        flightTableModel = new DefaultTableModel(flightColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        flightTable = new JTable(flightTableModel);
        flightTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        flightTable.setRowHeight(25);
        JScrollPane flightScrollPane = new JScrollPane(flightTable);
        flightScrollPane.setBorder(BorderFactory.createTitledBorder("航班列表"));

        // 订票按钮
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton bookButton = new JButton("预订此航班");
        bookButton.setBackground(new Color(76, 175, 80));
        bookButton.setForeground(Color.WHITE);
        bookButton.addActionListener(e -> bookFlight());
        buttonPanel.add(bookButton);

        panel.add(flightScrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        mainContentPanel.add(panel, "flightSearch");
    }

    // 创建我的订单面板
    private void createMyOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 245, 245));

        // 订单列表表格
        String[] orderColumnNames = {"订单ID", "航班号", "航空公司", "出发城市", "到达城市", "出发时间", "座位号", "总价", "状态", "订单时间"};
        orderTableModel = new DefaultTableModel(orderColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderTable = new JTable(orderTableModel);
        orderTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        orderTable.setRowHeight(25);
        JScrollPane orderScrollPane = new JScrollPane(orderTable);
        orderScrollPane.setBorder(BorderFactory.createTitledBorder("我的订单"));

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("刷新订单");
        refreshButton.setBackground(new Color(51, 51, 102));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> loadOrders());

        JButton cancelButton = new JButton("取消订单");
        cancelButton.setBackground(new Color(244, 67, 54));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.addActionListener(e -> cancelOrder());

        buttonPanel.add(refreshButton);
        buttonPanel.add(cancelButton);

        panel.add(orderScrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        mainContentPanel.add(panel, "myOrders");
    }

    // 创建个人信息面板
    private void createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 245, 245));

        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        infoPanel.add(new JLabel("用户名:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        infoPanel.add(new JLabel(currentUser.getUsername()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        infoPanel.add(new JLabel("姓名:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        infoPanel.add(new JLabel(currentUser.getFullName()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        infoPanel.add(new JLabel("邮箱:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        infoPanel.add(new JLabel(currentUser.getEmail()), gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        infoPanel.add(new JLabel("用户类型:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.WEST;
        infoPanel.add(new JLabel("普通用户"), gbc);

        panel.add(infoPanel, BorderLayout.CENTER);
        mainContentPanel.add(panel, "profile");
    }

    // 查询航班
    private void searchFlights() {
        String departureCity = departureCityField.getText().trim();
        String arrivalCity = arrivalCityField.getText().trim();
        String departureTime = departureTimeField.getText().trim();

        List<Flight> flights = flightService.searchFlights(departureCity, arrivalCity, departureTime);

        // 清空表格
        flightTableModel.setRowCount(0);

        // 添加数据到表格
        for (Flight flight : flights) {
            Object[] row = {
                    flight.getFlightNumber(),
                    flight.getAirline(),
                    flight.getDepartureCity(),
                    flight.getArrivalCity(),
                    flight.getDepartureTime(),
                    flight.getArrivalTime(),
                    flight.getPrice(),
                    flight.getAvailableSeats(),
                    flight.getStatus()
            };
            flightTableModel.addRow(row);
        }
    }

    // 预订航班
    private void bookFlight() {
        int selectedRow = flightTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个航班", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String flightNumber = (String) flightTableModel.getValueAt(selectedRow, 0);
        Flight flight = flightService.getFlightByNumber(flightNumber);
        if (flight == null) {
            JOptionPane.showMessageDialog(this, "航班不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 生成座位号（简单实现，实际应该根据航班座位情况分配）
        String seatNumber = "A" + (flight.getTotalSeats() - flight.getAvailableSeats() + 1);

        // 创建订单
        Order order = new Order();
        order.setUserId(currentUser.getId());
        order.setFlightId(flight.getId());
        order.setSeatNumber(seatNumber);
        order.setTotalPrice(flight.getPrice());
        order.setStatus("Confirmed");

        if (orderService.createOrder(order)) {
            JOptionPane.showMessageDialog(this, "航班预订成功！座位号：" + seatNumber, "成功", JOptionPane.INFORMATION_MESSAGE);
            searchFlights(); // 刷新航班列表
        } else {
            JOptionPane.showMessageDialog(this, "航班预订失败，可能是座位已满", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 加载订单
    private void loadOrders() {
        List<Order> orders = orderService.getOrdersByUserId(currentUser.getId());

        // 清空表格
        orderTableModel.setRowCount(0);

        // 添加数据到表格
        for (Order order : orders) {
            Flight flight = order.getFlight();
            Object[] row = {
                    order.getId(),
                    flight.getFlightNumber(),
                    flight.getAirline(),
                    flight.getDepartureCity(),
                    flight.getArrivalCity(),
                    flight.getDepartureTime(),
                    order.getSeatNumber(),
                    order.getTotalPrice(),
                    order.getStatus(),
                    order.getOrderDate()
            };
            orderTableModel.addRow(row);
        }
    }

    // 取消订单
    private void cancelOrder() {
        int selectedRow = orderTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个订单", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int orderId = (int) orderTableModel.getValueAt(selectedRow, 0);
        String status = (String) orderTableModel.getValueAt(selectedRow, 8);

        if ("Cancelled".equals(status)) {
            JOptionPane.showMessageDialog(this, "该订单已取消", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "确定要取消此订单吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (orderService.cancelOrder(orderId)) {
                JOptionPane.showMessageDialog(this, "订单取消成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadOrders(); // 刷新订单列表
            } else {
                JOptionPane.showMessageDialog(this, "订单取消失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // 显示指定面板
    private void showFlightSearchPanel() {
        CardLayout cl = (CardLayout) mainContentPanel.getLayout();
        cl.show(mainContentPanel, "flightSearch");
        searchFlights(); // 默认显示所有航班
    }

    private void showMyOrdersPanel() {
        CardLayout cl = (CardLayout) mainContentPanel.getLayout();
        cl.show(mainContentPanel, "myOrders");
        loadOrders(); // 加载订单数据
    }

    private void showProfilePanel() {
        CardLayout cl = (CardLayout) mainContentPanel.getLayout();
        cl.show(mainContentPanel, "profile");
    }

    // 退出登录
    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }
}