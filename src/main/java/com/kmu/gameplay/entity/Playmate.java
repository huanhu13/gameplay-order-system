package com.kmu.gameplay.entity;

import java.math.BigDecimal;
import java.util.Date;

/** 陪玩师实体，对应 gameplayorder.playmate */
public class Playmate {

    private Integer id;
    private String nickname;
    private String gameName;
    private BigDecimal price;
    private Integer status;
    private Date createTime;

    public Playmate() {
    }

    public Playmate(String nickname, String gameName, BigDecimal price) {
        this.nickname = nickname;
        this.gameName = gameName;
        this.price = price;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getGameName() { return gameName; }
    public void setGameName(String gameName) { this.gameName = gameName; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    /** EL 可以直接用 ${p.statusText} 取到 */
    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "已通过";
            case 2: return "已驳回";
            default: return "未知";
        }
    }
}
