package com.kmu.gameplay.service;

import com.kmu.gameplay.dao.UserDao;
import com.kmu.gameplay.entity.User;
import com.kmu.gameplay.exception.BusinessException;

import java.security.MessageDigest;
import java.sql.SQLException;

/**
 * 用户业务层：登录校验。
 * 数据库里存的是 MD5(密码)，这里对明文做同样摘要后比对；
 * 生产环境应改用 BCrypt/PBKDF2 + 加盐，本次实验课程基线内保持简单。
 */
public class UserService {

    private final UserDao dao = new UserDao();

    public User login(String username, String password) throws SQLException, BusinessException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new BusinessException("用户名和密码都不能为空");
        }
        User user = dao.findByUsername(username.trim());
        if (user == null || !md5(password).equalsIgnoreCase(user.getPasswordHash())) {
            // 不区分“用户不存在”和“密码错误”，避免被枚举用户名
            throw new BusinessException("用户名或密码错误");
        }
        user.setPasswordHash(null);
        return user;
    }

    private String md5(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(text.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("MD5 计算失败", e);
        }
    }
}
