package com.airline.gui;

import com.airline.model.Flight;
import com.airline.service.FlightService;

import javax.swing.*;
import javax.swing.text.DateFormatter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AddFlightDialog extends JDialog {
    private JTextField flightNumberField;
    private JTextField airlineField;
    private JTextField departureCityField;
    private JTextField arrivalCityField;
    private JSpinner departureTimeSpinner;
    private JSpinner arrivalTimeSpinner;
    private JTextField priceField;
    private JTextField totalSeatsField;
    private JButton addButton;
    private JButton cancelButton;
    private boolean isAdded = false;
    private FlightService flightService;
    private SimpleDateFormat dateFormat;

    public AddFlightDialog(JFrame parent) {
        super(parent, "添加航班", true);
        this.flightService = new FlightService();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 450);
        setLocationRelativeTo(getParent());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(245, 245, 245));

        // 表单面板
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // 航班号
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        formPanel.add(new JLabel("航班号:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        flightNumberField = new JTextField(25);
        flightNumberField.setPreferredSize(new Dimension(300, 25));
        formPanel.add(flightNumberField, gbc);

        // 航空公司
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        formPanel.add(new JLabel("航空公司:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        airlineField = new JTextField(25);
        airlineField.setPreferredSize(new Dimension(300, 25));
        formPanel.add(airlineField, gbc);

        // 出发城市
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        formPanel.add(new JLabel("出发城市:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        departureCityField = new JTextField(25);
        departureCityField.setPreferredSize(new Dimension(300, 25));
        formPanel.add(departureCityField, gbc);

        // 到达城市
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        formPanel.add(new JLabel("到达城市:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        arrivalCityField = new JTextField(25);
        arrivalCityField.setPreferredSize(new Dimension(300, 25));
        formPanel.add(arrivalCityField, gbc);

        // 出发时间
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        formPanel.add(new JLabel("出发时间:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        departureTimeSpinner = createDateTimeSpinner();
        departureTimeSpinner.setPreferredSize(new Dimension(300, 25));
        formPanel.add(departureTimeSpinner, gbc);

        // 到达时间
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        formPanel.add(new JLabel("到达时间:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        arrivalTimeSpinner = createDateTimeSpinner();
        arrivalTimeSpinner.setPreferredSize(new Dimension(300, 25));
        formPanel.add(arrivalTimeSpinner, gbc);

        // 价格
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        formPanel.add(new JLabel("价格:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        priceField = new JTextField(25);
        priceField.setPreferredSize(new Dimension(300, 25));
        formPanel.add(priceField, gbc);

        // 总座位数
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0;
        formPanel.add(new JLabel("总座位数:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 7;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        totalSeatsField = new JTextField(25);
        totalSeatsField.setPreferredSize(new Dimension(300, 25));
        formPanel.add(totalSeatsField, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        addButton = new JButton("添加");
        addButton.setBackground(new Color(76, 175, 80));
        addButton.setForeground(Color.WHITE);
        addButton.setPreferredSize(new Dimension(100, 30));
        addButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        addButton.addActionListener(new AddAction());

        cancelButton = new JButton("取消");
        cancelButton.setBackground(new Color(158, 158, 158));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setPreferredSize(new Dimension(100, 30));
        cancelButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // 创建日期时间选择器
    private JSpinner createDateTimeSpinner() {
        // 创建日期时间模型，默认值为当前时间
        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.SECOND);
        JSpinner spinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd HH:mm:ss");
        spinner.setEditor(dateEditor);
        return spinner;
    }

    private class AddAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // 获取用户输入
            String flightNumber = flightNumberField.getText().trim();
            String airline = airlineField.getText().trim();
            String departureCity = departureCityField.getText().trim();
            String arrivalCity = arrivalCityField.getText().trim();
            
            // 从Spinner中获取日期时间
            String departureTime = dateFormat.format((Date) departureTimeSpinner.getValue());
            String arrivalTime = dateFormat.format((Date) arrivalTimeSpinner.getValue());
            
            String priceStr = priceField.getText().trim();
            String totalSeatsStr = totalSeatsField.getText().trim();

            // 表单验证
            if (flightNumber.isEmpty() || airline.isEmpty() || departureCity.isEmpty() ||
                    arrivalCity.isEmpty() || priceStr.isEmpty() || totalSeatsStr.isEmpty()) {
                JOptionPane.showMessageDialog(AddFlightDialog.this, "所有字段不能为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 验证价格格式
            double price;
            try {
                price = Double.parseDouble(priceStr);
                if (price <= 0) {
                    JOptionPane.showMessageDialog(AddFlightDialog.this, "价格必须大于0", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(AddFlightDialog.this, "价格必须是数字", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 验证总座位数格式
            int totalSeats;
            try {
                totalSeats = Integer.parseInt(totalSeatsStr);
                if (totalSeats <= 0) {
                    JOptionPane.showMessageDialog(AddFlightDialog.this, "总座位数必须大于0", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(AddFlightDialog.this, "总座位数必须是整数", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 创建航班对象
            Flight flight = new Flight();
            flight.setFlightNumber(flightNumber);
            flight.setAirline(airline);
            flight.setDepartureCity(departureCity);
            flight.setArrivalCity(arrivalCity);
            flight.setDepartureTime(departureTime);
            flight.setArrivalTime(arrivalTime);
            flight.setPrice(price);
            flight.setTotalSeats(totalSeats);
            flight.setAvailableSeats(totalSeats);
            flight.setStatus("Available");

            // 添加航班
            if (flightService.addFlight(flight)) {
                JOptionPane.showMessageDialog(AddFlightDialog.this, "航班添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                isAdded = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(AddFlightDialog.this, "航班添加失败，可能是航班号已存在", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public boolean isAdded() {
        return isAdded;
    }
}