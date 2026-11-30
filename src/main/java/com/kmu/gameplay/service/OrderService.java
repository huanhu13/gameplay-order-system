package com.kmu.gameplay.service;

import com.kmu.gameplay.dao.OrderDao;
import com.kmu.gameplay.dao.PlaymateDao;
import com.kmu.gameplay.entity.Order;
import com.kmu.gameplay.entity.Playmate;
import com.kmu.gameplay.exception.BusinessException;

import java.math.BigDecimal;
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

    public List<Order> listAll() throws SQLException {
        return orderDao.findAll();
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
}
