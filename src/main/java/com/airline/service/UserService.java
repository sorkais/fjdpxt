package com.airline.service;

import com.airline.dao.UserDAO;
import com.airline.model.User;

import java.util.List;

public class UserService {
    private UserDAO userDAO = new UserDAO();

    // 用户注册
    public boolean registerUser(String username, String password, String email, String fullName) {
        // 检查用户名是否已存在
        if (userDAO.isUsernameExists(username)) {
            return false;
        }
        // 检查邮箱是否已存在
        if (userDAO.isEmailExists(email)) {
            return false;
        }
        // 创建普通用户
        User user = new User(username, password, email, fullName, false);
        return userDAO.registerUser(user);
    }

    // 用户登录
    public User loginUser(String username, String password) {
        return userDAO.loginUser(username, password);
    }

    // 更新用户信息
    public boolean updateUser(User user) {
        return userDAO.updateUser(user);
    }

    // 删除用户
    public boolean deleteUser(int id) {
        return userDAO.deleteUser(id);
    }

    // 获取所有用户
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    // 根据ID获取用户
    public User getUserById(int id) {
        return userDAO.getUserById(id);
    }

    // 根据用户名获取用户
    public User getUserByUsername(String username) {
        return userDAO.getUserByUsername(username);
    }
}