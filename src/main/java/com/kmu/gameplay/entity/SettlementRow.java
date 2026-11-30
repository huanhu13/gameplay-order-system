package com.kmu.gameplay.entity;

import java.math.BigDecimal;

/** 结算汇总行：按陪玩师聚合已完成订单，不是一张表的映射 */
public class SettlementRow {

    private Integer playmateId;
    private String nickname;
    private String gameName;
    private Integer doneCount;
    private Integer totalHours;
    private BigDecimal totalMoney;       // 已完成订单总额
    private BigDecimal pendingMoney;     // 其中尚未结算的部分
    private BigDecimal settledMoney;     // 其中已结算的部分
    private BigDecimal avgScore;         // 平均评分，无评价时为 null

    public Integer getPlaymateId() { return playmateId; }
    public void setPlaymateId(Integer playmateId) { this.playmateId = playmateId; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getGameName() { return gameName; }
    public void setGameName(String gameName) { this.gameName = gameName; }

    public Integer getDoneCount() { return doneCount; }
    public void setDoneCount(Integer doneCount) { this.doneCount = doneCount; }

    public Integer getTotalHours() { return totalHours; }
    public void setTotalHours(Integer totalHours) { this.totalHours = totalHours; }

    public BigDecimal getTotalMoney() { return totalMoney; }
    public void setTotalMoney(BigDecimal totalMoney) { this.totalMoney = totalMoney; }

    public BigDecimal getPendingMoney() { return pendingMoney; }
    public void setPendingMoney(BigDecimal pendingMoney) { this.pendingMoney = pendingMoney; }

    public BigDecimal getSettledMoney() { return settledMoney; }
    public void setSettledMoney(BigDecimal settledMoney) { this.settledMoney = settledMoney; }

    public BigDecimal getAvgScore() { return avgScore; }
    public void setAvgScore(BigDecimal avgScore) { this.avgScore = avgScore; }

    public boolean isSettledAll() {
        return pendingMoney == null || pendingMoney.compareTo(BigDecimal.ZERO) <= 0;
    }
}
