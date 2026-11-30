package com.kmu.gameplay.dao;

import com.kmu.gameplay.entity.Order;
import com.kmu.gameplay.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** 订单 DAO：列表联表带出陪玩师昵称，插入返回自增主键 */
public class OrderDao {

    public List<Order> findAll() throws SQLException {
        String sql = "SELECT o.id, o.order_no, o.playmate_id, p.nickname AS playmate_nickname, o.customer_name, "
                + "o.appoint_time, o.hours, o.total_money, o.status, o.create_time, r.score AS review_score "
                + "FROM orders o LEFT JOIN playmate p ON p.id = o.playmate_id "
                + "LEFT JOIN review r ON r.order_id = o.id "
                + "ORDER BY o.id DESC";
        List<Order> list = new ArrayList<Order>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public int insert(Order o) throws SQLException {
        String sql = "INSERT INTO orders(order_no, playmate_id, customer_name, appoint_time, hours, total_money, status, create_time) "
                + "VALUES(?,?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getOrderNo());
            ps.setInt(2, o.getPlaymateId());
            ps.setString(3, o.getCustomerName());
            ps.setTimestamp(4, new Timestamp(o.getAppointTime().getTime()));
            ps.setInt(5, o.getHours());
            ps.setBigDecimal(6, o.getTotalMoney());
            ps.setInt(7, o.getStatus() == null ? 0 : o.getStatus());
            ps.setTimestamp(8, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** 同一陪玩师同一时间段是否有未完成订单，用于业务校验 */
    public boolean existsConflict(int playmateId, Timestamp appointTime) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE playmate_id = ? AND appoint_time = ? AND status IN (0,1)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playmateId);
            ps.setTimestamp(2, appointTime);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setOrderNo(rs.getString("order_no"));
        o.setPlaymateId(rs.getInt("playmate_id"));
        o.setPlaymateNickname(rs.getString("playmate_nickname"));
        o.setCustomerName(rs.getString("customer_name"));
        o.setAppointTime(rs.getTimestamp("appoint_time"));
        o.setHours(rs.getInt("hours"));
        o.setTotalMoney(rs.getBigDecimal("total_money"));
        o.setStatus(rs.getInt("status"));
        o.setCreateTime(rs.getTimestamp("create_time"));
        int score = rs.getInt("review_score");
        o.setReviewScore(rs.wasNull() ? null : Integer.valueOf(score));
        return o;
    }

    public Order findById(int id) throws SQLException {
        String sql = "SELECT o.id, o.order_no, o.playmate_id, p.nickname AS playmate_nickname, o.customer_name, "
                + "o.appoint_time, o.hours, o.total_money, o.status, o.create_time, r.score AS review_score "
                + "FROM orders o LEFT JOIN playmate p ON p.id = o.playmate_id "
                + "LEFT JOIN review r ON r.order_id = o.id WHERE o.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 状态流转：用 WHERE id=? AND status=? 做条件更新，返回影响行数。
     * 返回 0 说明状态已被别人改过（连点两次只会有一次成功），由 Service 转成业务提示。
     */
    public int updateStatus(int id, int expectStatus, int newStatus) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ? AND status = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStatus);
            ps.setInt(2, id);
            ps.setInt(3, expectStatus);
            return ps.executeUpdate();
        }
    }
}
