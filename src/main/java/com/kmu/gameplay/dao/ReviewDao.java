package com.kmu.gameplay.dao;

import com.kmu.gameplay.entity.Review;
import com.kmu.gameplay.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** 评价 DAO。订单与评价是一对一，唯一约束 uk_order 兜底 */
public class ReviewDao {

    public boolean existsByOrder(int orderId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM review WHERE order_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insert(Review r) throws SQLException {
        String sql = "INSERT INTO review(order_id, score, content, create_time) VALUES(?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getOrderId());
            ps.setInt(2, r.getScore());
            ps.setString(3, r.getContent());
            ps.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** 评价列表：带出订单号与陪玩师昵称，按时间倒序 */
    public List<Review> findAll() throws SQLException {
        String sql = "SELECT r.id, r.order_id, r.score, r.content, r.create_time, o.order_no, p.nickname AS playmate_nickname "
                + "FROM review r "
                + "LEFT JOIN orders o ON o.id = r.order_id "
                + "LEFT JOIN playmate p ON p.id = o.playmate_id "
                + "ORDER BY r.id DESC";
        List<Review> list = new ArrayList<Review>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Review r = new Review();
                r.setId(rs.getInt("id"));
                r.setOrderId(rs.getInt("order_id"));
                r.setOrderNo(rs.getString("order_no"));
                r.setPlaymateNickname(rs.getString("playmate_nickname"));
                r.setScore(rs.getInt("score"));
                r.setContent(rs.getString("content"));
                r.setCreateTime(rs.getTimestamp("create_time"));
                list.add(r);
            }
        }
        return list;
    }
}
