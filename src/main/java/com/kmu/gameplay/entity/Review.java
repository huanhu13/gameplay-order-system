package com.kmu.gameplay.entity;

import java.util.Date;

/** 订单评价，对应 gameplayorder.review。一笔订单最多一条 */
public class Review {

    private Integer id;
    private Integer orderId;
    private String orderNo;        // 联表带出的展示字段
    private String playmateNickname;
    private Integer score;
    private String content;
    private Date createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }

    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }

    public String getPlaymateNickname() { return playmateNickname; }
    public void setPlaymateNickname(String playmateNickname) { this.playmateNickname = playmateNickname; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public String getScoreText() {
        if (score == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            sb.append(i < score ? "★" : "☆");
        }
        return sb.toString();
    }
}
