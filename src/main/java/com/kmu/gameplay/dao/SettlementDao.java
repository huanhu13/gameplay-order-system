package com.kmu.gameplay.dao;

import com.kmu.gameplay.entity.SettlementRow;
import com.kmu.gameplay.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** 结算 DAO：按陪玩师聚合已完成订单；结算动作以条件更新保证幂等 */
public class SettlementDao {

    public List<SettlementRow> aggregate() throws SQLException {
        String sql = "SELECT p.id, p.nickname, p.game_name, "
                + "COUNT(o.id) AS done_count, IFNULL(SUM(o.hours),0) AS total_hours, "
                + "IFNULL(SUM(o.total_money),0) AS total_money, "
                + "IFNULL(SUM(CASE WHEN o.settled = 0 THEN o.total_money ELSE 0 END),0) AS pending_money, "
                + "IFNULL(SUM(CASE WHEN o.settled = 1 THEN o.total_money ELSE 0 END),0) AS settled_money, "
                + "AVG(r.score) AS avg_score "
                + "FROM playmate p "
                + "JOIN orders o ON o.playmate_id = p.id AND o.status = 2 "
                + "LEFT JOIN review r ON r.order_id = o.id "
                + "GROUP BY p.id, p.nickname, p.game_name "
                + "ORDER BY total_money DESC";
        List<SettlementRow> list = new ArrayList<SettlementRow>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SettlementRow r = new SettlementRow();
                r.setPlaymateId(rs.getInt("id"));
                r.setNickname(rs.getString("nickname"));
                r.setGameName(rs.getString("game_name"));
                r.setDoneCount(rs.getInt("done_count"));
                r.setTotalHours(rs.getInt("total_hours"));
                r.setTotalMoney(rs.getBigDecimal("total_money"));
                r.setPendingMoney(rs.getBigDecimal("pending_money"));
                r.setSettledMoney(rs.getBigDecimal("settled_money"));
                r.setAvgScore(rs.getBigDecimal("avg_score"));
                list.add(r);
            }
        }
        return list;
    }

    /** 在给定连接上统计待结算金额，供结算事务使用 */
    public java.math.BigDecimal sumPending(Connection conn, int playmateId) throws SQLException {
        String sql = "SELECT IFNULL(SUM(total_money),0) FROM orders "
                + "WHERE playmate_id = ? AND status = 2 AND settled = 0";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playmateId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : java.math.BigDecimal.ZERO;
            }
        }
    }

    /** 把该陪玩师所有已完成且未结算的订单标记为已结算，返回影响行数 */
    public int markSettled(Connection conn, int playmateId) throws SQLException {
        String sql = "UPDATE orders SET settled = 1, settled_time = NOW() "
                + "WHERE playmate_id = ? AND status = 2 AND settled = 0";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playmateId);
            return ps.executeUpdate();
        }
    }
}
