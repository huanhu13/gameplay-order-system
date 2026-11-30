package com.kmu.gameplay.entity;

import java.math.BigDecimal;
import java.util.Date;

/** 订单实体，对应 gameplayorder.orders */
public class Order {

    private Integer id;
    private String orderNo;
    private Integer playmateId;
    private String playmateNickname;   // 联表带出的展示字段
    private String customerName;
    private Date appointTime;
    private Integer hours;
    private BigDecimal totalMoney;
    private Integer status;
    private Date createTime;
    private Integer reviewScore;       // 联表带出的评价分数，null 表示未评价

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }

    public Integer getPlaymateId() { return playmateId; }
    public void setPlaymateId(Integer playmateId) { this.playmateId = playmateId; }

    public String getPlaymateNickname() { return playmateNickname; }
    public void setPlaymateNickname(String playmateNickname) { this.playmateNickname = playmateNickname; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Date getAppointTime() { return appointTime; }
    public void setAppointTime(Date appointTime) { this.appointTime = appointTime; }

    public Integer getHours() { return hours; }
    public void setHours(Integer hours) { this.hours = hours; }

    public BigDecimal getTotalMoney() { return totalMoney; }
    public void setTotalMoney(BigDecimal totalMoney) { this.totalMoney = totalMoney; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Integer getReviewScore() { return reviewScore; }
    public void setReviewScore(Integer reviewScore) { this.reviewScore = reviewScore; }

    public boolean isReviewed() { return reviewScore != null; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待接单";
            case 1: return "进行中";
            case 2: return "已完成";
            case 3: return "已取消";
            default: return "未知";
        }
    }
}
