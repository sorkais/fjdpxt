package com.airline.gui;

import com.airline.model.Flight;
import com.airline.model.Order;
import com.airline.model.User;
import com.airline.service.FlightService;
import com.airline.service.OrderService;
import com.airline.service.UserService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class AdminMainFrame extends JFrame {
    private User currentUser;
    private UserService userService;
    private FlightService flightService;
    private OrderService orderService;
    private JPanel mainContentPanel;
    private JTable userTable;
    private JTable flightTable;
    private JTable orderTable;
    private DefaultTableModel userTableModel;
    private DefaultTableModel flightTableModel;
    private DefaultTableModel orderTableModel;

    public AdminMainFrame(User user) {
        this.currentUser = user;
        this.userService = new UserService();
        this.flightService = new FlightService();
        this.orderService = new OrderService();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("飞机订票系统 - 管理员中心");
        setSize(1100, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 创建菜单栏
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(51, 51, 102));

        // 用户管理菜单
        JMenu userMenu = new JMenu("用户管理");
        userMenu.setForeground(Color.WHITE);
        userMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JMenuItem manageUsersItem = new JMenuItem("管理用户");
        manageUsersItem.addActionListener(e -> showUserManagementPanel());
        userMenu.add(manageUsersItem);

        // 航班管理菜单
        JMenu flightMenu = new JMenu("航班管理");
        flightMenu.setForeground(Color.WHITE);
        flightMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JMenuItem manageFlightsItem = new JMenuItem("管理航班");
        manageFlightsItem.addActionListener(e -> showFlightManagementPanel());
        flightMenu.add(manageFlightsItem);

        // 订单管理菜单
        JMenu orderMenu = new JMenu("订单管理");
        orderMenu.setForeground(Color.WHITE);
        orderMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JMenuItem manageOrdersItem = new JMenuItem("管理订单");
        manageOrdersItem.addActionListener(e -> showOrderManagementPanel());
        orderMenu.add(manageOrdersItem);

        // 管理员菜单
        JMenu adminMenu = new JMenu("管理员");
        adminMenu.setForeground(Color.WHITE);
        adminMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JMenuItem logoutItem = new JMenuItem("退出登录");
        logoutItem.addActionListener(e -> logout());
        adminMenu.add(logoutItem);

        menuBar.add(userMenu);
        menuBar.add(flightMenu);
        menuBar.add(orderMenu);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(adminMenu);

        setJMenuBar(menuBar);

        // 主内容面板
        mainContentPanel = new JPanel();
        mainContentPanel.setLayout(new CardLayout());
        add(mainContentPanel, BorderLayout.CENTER);

        // 创建各个功能面板
        createUserManagementPanel();
        createFlightManagementPanel();
        createOrderManagementPanel();

        // 默认显示用户管理面板
        showUserManagementPanel();
    }

    // 创建用户管理面板
    private void createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 245, 245));

        // 用户列表表格
        String[] userColumnNames = {"ID", "用户名", "邮箱", "姓名", "是否管理员", "创建时间"};
        userTableModel = new DefaultTableModel(userColumnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        userTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        userTable.setRowHeight(25);
        JScrollPane userScrollPane = new JScrollPane(userTable);
        userScrollPane.setBorder(BorderFactory.createTitledBorder("用户列表"));

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("添加用户");
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> addUser());

        JButton deleteButton = new JButton("删除用户");
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> deleteUser());

        JButton refreshButton = new JButton("刷新列表");
        refreshButton.setBackground(new Color(51, 51, 102));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> loadUsers());

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        panel.add(userScrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        mainContentPanel.add(panel, "userManagement");
    }

    // 创建航班管理面板
    private void createFlightManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 245, 245));

        // 航班列表表格
        String[] flightColumnNames = {"ID", "航班号", "航空公司", "出发城市", "到达城市", "出发时间", "到达时间", "价格", "总座位", "可用座位", "状态"};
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

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("添加航班");
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> addFlight());

        JButton editButton = new JButton("编辑航班");
        editButton.setBackground(new Color(33, 150, 243));
        editButton.setForeground(Color.WHITE);
        editButton.addActionListener(e -> editFlight());

        JButton deleteButton = new JButton("删除航班");
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> deleteFlight());

        JButton refreshButton = new JButton("刷新列表");
        refreshButton.setBackground(new Color(51, 51, 102));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> loadFlights());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        panel.add(flightScrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        mainContentPanel.add(panel, "flightManagement");
    }

    // 创建订单管理面板
    private void createOrderManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 245, 245));

        // 订单列表表格
        String[] orderColumnNames = {"订单ID", "用户名", "航班号", "出发城市", "到达城市", "座位号", "总价", "状态", "订单时间"};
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
        orderScrollPane.setBorder(BorderFactory.createTitledBorder("订单列表"));

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("刷新列表");
        refreshButton.setBackground(new Color(51, 51, 102));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> loadOrders());

        buttonPanel.add(refreshButton);

        panel.add(orderScrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        mainContentPanel.add(panel, "orderManagement");
    }

    // 加载用户列表
    private void loadUsers() {
        List<User> users = userService.getAllUsers();
        userTableModel.setRowCount(0);
        for (User user : users) {
            Object[] row = {
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getFullName(),
                    user.isAdmin() ? "是" : "否",
                    user.getCreatedAt()
            };
            userTableModel.addRow(row);
        }
    }

    // 加载航班列表
    private void loadFlights() {
        List<Flight> flights = flightService.getAllFlights();
        flightTableModel.setRowCount(0);
        for (Flight flight : flights) {
            Object[] row = {
                    flight.getId(),
                    flight.getFlightNumber(),
                    flight.getAirline(),
                    flight.getDepartureCity(),
                    flight.getArrivalCity(),
                    flight.getDepartureTime(),
                    flight.getArrivalTime(),
                    flight.getPrice(),
                    flight.getTotalSeats(),
                    flight.getAvailableSeats(),
                    flight.getStatus()
            };
            flightTableModel.addRow(row);
        }
    }

    // 加载订单列表
    private void loadOrders() {
        List<Order> orders = orderService.getAllOrders();
        orderTableModel.setRowCount(0);
        for (Order order : orders) {
            Object[] row = {
                    order.getId(),
                    order.getUser().getUsername(),
                    order.getFlight().getFlightNumber(),
                    order.getFlight().getDepartureCity(),
                    order.getFlight().getArrivalCity(),
                    order.getSeatNumber(),
                    order.getTotalPrice(),
                    order.getStatus(),
                    order.getOrderDate()
            };
            orderTableModel.addRow(row);
        }
    }

    // 添加用户
    private void addUser() {
        // 简单实现，实际应该创建一个对话框来输入用户信息
        JOptionPane.showMessageDialog(this, "添加用户功能开发中", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    // 删除用户
    private void deleteUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个用户", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int userId = (int) userTableModel.getValueAt(selectedRow, 0);
        String username = (String) userTableModel.getValueAt(selectedRow, 1);

        // 不能删除当前登录的管理员
        if (userId == currentUser.getId()) {
            JOptionPane.showMessageDialog(this, "不能删除当前登录的管理员账号", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除用户 " + username + " 吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (userService.deleteUser(userId)) {
                JOptionPane.showMessageDialog(this, "用户删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadUsers();
            } else {
                JOptionPane.showMessageDialog(this, "用户删除失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // 添加航班
    private void addFlight() {
        // 使用添加航班对话框
        AddFlightDialog dialog = new AddFlightDialog(this);
        dialog.setVisible(true);
        
        // 如果成功添加了航班，刷新列表
        if (dialog.isAdded()) {
            loadFlights();
        }
    }

    // 编辑航班
    private void editFlight() {
        int selectedRow = flightTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个航班", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int flightId = (int) flightTableModel.getValueAt(selectedRow, 0);
        Flight flight = flightService.getFlightById(flightId);
        if (flight == null) {
            JOptionPane.showMessageDialog(this, "航班不存在", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 使用编辑航班对话框
        EditFlightDialog dialog = new EditFlightDialog(this, flight);
        dialog.setVisible(true);
        
        // 如果成功更新了航班，刷新列表
        if (dialog.isSaved()) {
            loadFlights();
        }
    }

    // 删除航班
    private void deleteFlight() {
        int selectedRow = flightTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个航班", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int flightId = (int) flightTableModel.getValueAt(selectedRow, 0);
        String flightNumber = (String) flightTableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this, "确定要删除航班 " + flightNumber + " 吗？", "确认", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (flightService.deleteFlight(flightId)) {
                JOptionPane.showMessageDialog(this, "航班删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                loadFlights();
            } else {
                JOptionPane.showMessageDialog(this, "航班删除失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // 显示指定面板
    private void showUserManagementPanel() {
        CardLayout cl = (CardLayout) mainContentPanel.getLayout();
        cl.show(mainContentPanel, "userManagement");
        loadUsers(); // 加载用户数据
    }

    private void showFlightManagementPanel() {
        CardLayout cl = (CardLayout) mainContentPanel.getLayout();
        cl.show(mainContentPanel, "flightManagement");
        loadFlights(); // 加载航班数据
    }

    private void showOrderManagementPanel() {
        CardLayout cl = (CardLayout) mainContentPanel.getLayout();
        cl.show(mainContentPanel, "orderManagement");
        loadOrders(); // 加载订单数据
    }

    // 退出登录
    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }
}