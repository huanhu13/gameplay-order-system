package com.kmu.gameplay.dao;

import com.kmu.gameplay.entity.User;
import com.kmu.gameplay.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** 用户 DAO：只按用户名查一条，密码比对放在 Service 层 */
public class UserDao {

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, nickname, role, password FROM sys_user WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setNickname(rs.getString("nickname"));
                    u.setRole(rs.getInt("role"));
                    // 密码只在 Service 内部用，不放进 User 的 getter，避免带到页面
                    u.setPasswordHash(rs.getString("password"));
                    return u;
                }
                return null;
            }
        }
    }
}
