package com.kmu.gameplay.service;

import com.kmu.gameplay.dao.OrderDao;
import com.kmu.gameplay.dao.PlaymateDao;
import com.kmu.gameplay.dao.ReviewDao;
import com.kmu.gameplay.dao.SettlementDao;
import com.kmu.gameplay.entity.Order;
import com.kmu.gameplay.entity.Playmate;
import com.kmu.gameplay.entity.Review;
import com.kmu.gameplay.entity.SettlementRow;
import com.kmu.gameplay.exception.BusinessException;
import com.kmu.gameplay.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * 订单业务层。核心业务规则（不是单纯 CRUD）：
 * 1) 预约时间必须晚于当前时间，且不超过 30 天；
 * 2) 陪玩时长 1~8 小时；
 * 3) 总金额由陪玩师时薪 × 时长在服务端计算，前端传值一律不采信；
 * 4) 同一陪玩师同一预约时间不允许存在两笔未完成订单。
 */
public class OrderService {

    private static final SimpleDateFormat FMT = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
    private static final int MAX_DAYS = 30;

    private final OrderDao orderDao = new OrderDao();
    private final PlaymateDao playmateDao = new PlaymateDao();
    private final ReviewDao reviewDao = new ReviewDao();
    private final SettlementDao settlementDao = new SettlementDao();

    public List<Order> listAll() throws SQLException {
        return orderDao.findAll();
    }

    public Order find(String idText) throws SQLException, BusinessException {
        return orderDao.findById(parseId(idText));
    }

    public int create(String playmateIdText, String customerName, String appointText, String hoursText)
            throws SQLException, BusinessException {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new BusinessException("下单人不能为空");
        }
        if (customerName.trim().length() > 50) {
            throw new BusinessException("下单人不能超过 50 个字符");
        }

        int playmateId;
        try {
            playmateId = Integer.parseInt(playmateIdText);
        } catch (Exception e) {
            throw new BusinessException("请选择陪玩师");
        }
        Playmate playmate = playmateDao.findById(playmateId);
        if (playmate == null) {
            throw new BusinessException("陪玩师不存在，可能已被删除");
        }

        Timestamp appointTime;
        try {
            appointTime = new Timestamp(FMT.parse(appointText).getTime());
        } catch (ParseException e) {
            throw new BusinessException("预约时间格式不正确");
        }
        long now = System.currentTimeMillis();
        if (appointTime.getTime() <= now) {
            throw new BusinessException("预约时间不能早于当前时间");
        }
        if (appointTime.getTime() - now > MAX_DAYS * 24L * 3600 * 1000) {
            throw new BusinessException("预约时间不能超过 " + MAX_DAYS + " 天");
        }

        int hours;
        try {
            hours = Integer.parseInt(hoursText);
        } catch (Exception e) {
            throw new BusinessException("陪玩时长必须是整数小时");
        }
        if (hours < 1 || hours > 8) {
            throw new BusinessException("陪玩时长必须在 1 ~ 8 小时之间");
        }

        if (orderDao.existsConflict(playmateId, appointTime)) {
            throw new BusinessException("该陪玩师在这个时间已有未完成订单，请换一个时间");
        }

        Order o = new Order();
        o.setOrderNo("GP" + System.currentTimeMillis());
        o.setPlaymateId(playmateId);
        o.setCustomerName(customerName.trim());
        o.setAppointTime(appointTime);
        o.setHours(hours);
        // 金额服务端计算，避免前端篡改价格
        o.setTotalMoney(playmate.getPrice().multiply(BigDecimal.valueOf(hours)));
        o.setStatus(0);
        return orderDao.insert(o);
    }

    // ===== 状态流转：0 待接单 --接单--> 1 进行中 --完成--> 2 已完成 =====

    public void accept(String idText) throws SQLException, BusinessException {
        int id = parseId(idText);
        Order o = orderDao.findById(id);
        if (o == null) {
            throw new BusinessException("订单不存在");
        }
        if (o.getStatus() != 0) {
            throw new BusinessException("只有待接单的订单可以接单，当前状态：" + o.getStatusText());
        }
        if (orderDao.updateStatus(id, 0, 1) == 0) {
            throw new BusinessException("接单失败：订单状态已变化，请刷新后重试");
        }
    }

    public void finish(String idText) throws SQLException, BusinessException {
        int id = parseId(idText);
        Order o = orderDao.findById(id);
        if (o == null) {
            throw new BusinessException("订单不存在");
        }
        if (o.getStatus() != 1) {
            throw new BusinessException("只有进行中的订单可以确认完成，当前状态：" + o.getStatusText());
        }
        if (orderDao.updateStatus(id, 1, 2) == 0) {
            throw new BusinessException("确认完成失败：订单状态已变化，请刷新后重试");
        }
    }

    // ===== 评价 =====

    public List<Review> listReviews() throws SQLException {
        return reviewDao.findAll();
    }

    public int createReview(String orderIdText, String scoreText, String content)
            throws SQLException, BusinessException {
        int orderId = parseId(orderIdText);
        Order o = orderDao.findById(orderId);
        if (o == null) {
            throw new BusinessException("订单不存在");
        }
        if (o.getStatus() != 2) {
            throw new BusinessException("只有已完成的订单可以评价，当前状态：" + o.getStatusText());
        }
        if (reviewDao.existsByOrder(orderId)) {
            throw new BusinessException("该订单已经评价过，不能重复评价");
        }
        int score;
        try {
            score = Integer.parseInt(scoreText);
        } catch (Exception e) {
            throw new BusinessException("请选择 1 ~ 5 分的评分");
        }
        if (score < 1 || score > 5) {
            throw new BusinessException("评分必须在 1 ~ 5 之间");
        }
        if (content != null && content.trim().length() > 200) {
            throw new BusinessException("评价内容不能超过 200 个字符");
        }
        Review r = new Review();
        r.setOrderId(orderId);
        r.setScore(score);
        r.setContent(content == null || content.trim().isEmpty() ? null : content.trim());
        return reviewDao.insert(r);
    }

    // ===== 结算 =====

    public List<SettlementRow> settlementRows() throws SQLException {
        return settlementDao.aggregate();
    }

    /** 结算某位陪玩师的全部待结算订单：金额统计与标记在同一个事务里，避免「算出来的钱」和「标掉的单」不一致 */
    public BigDecimal settle(String playmateIdText) throws SQLException, BusinessException {
        int playmateId = parseId(playmateIdText);
        Connection conn = DBUtil.getConnection();
        try {
            conn.setAutoCommit(false);
            BigDecimal pending = settlementDao.sumPending(conn, playmateId);
            if (pending.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("该陪玩师没有待结算的已完成订单");
            }
            int rows = settlementDao.markSettled(conn, playmateId);
            conn.commit();
            if (rows == 0) {
                throw new BusinessException("结算未生效，请刷新后重试");
            }
            return pending;
        } catch (BusinessException e) {
            conn.rollback();
            throw e;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignore) { }
        }
    }

    private int parseId(String text) throws BusinessException {
        try {
            return Integer.parseInt(text);
        } catch (Exception e) {
            throw new BusinessException("编号不合法");
        }
    }
}
