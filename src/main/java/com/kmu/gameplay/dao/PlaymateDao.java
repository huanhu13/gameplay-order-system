package com.kmu.gameplay.dao;

import com.kmu.gameplay.entity.Playmate;
import com.kmu.gameplay.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 实验三重构后的 DAO：
 * 1) 使用 try-with-resources，Connection/PreparedStatement/ResultSet 自动关闭，去掉重复 finally；
 * 2) 结果集映射抽成 mapRow，异常统一向上抛 SQLException，不在 DAO 里 printStackTrace；
 * 3) 新增 countByGame 方法，供页面统计使用。
 */
public class PlaymateDao {

    private static final String BASE_COLUMNS =
            "id, nickname, game_name, price, status, create_time";

    public List<Playmate> findAll() throws SQLException {
        String sql = "SELECT " + BASE_COLUMNS + " FROM playmate ORDER BY id DESC";
        List<Playmate> list = new ArrayList<Playmate>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int insert(Playmate p) throws SQLException {
        String sql = "INSERT INTO playmate(nickname, game_name, price, status, create_time) VALUES(?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNickname());
            ps.setString(2, p.getGameName());
            ps.setBigDecimal(3, p.getPrice());
            ps.setInt(4, p.getStatus() == null ? 0 : p.getStatus());
            ps.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public int countByGame(String gameName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM playmate WHERE game_name = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gameName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** 按主键查询，供订单模块取时薪 */
    public Playmate findById(int id) throws SQLException {
        String sql = "SELECT " + BASE_COLUMNS + " FROM playmate WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }
    private Playmate mapRow(ResultSet rs) throws SQLException {
        Playmate p = new Playmate();
        p.setId(rs.getInt("id"));
        p.setNickname(rs.getString("nickname"));
        p.setGameName(rs.getString("game_name"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setStatus(rs.getInt("status"));
        p.setCreateTime(rs.getTimestamp("create_time"));
        return p;
    }
}
