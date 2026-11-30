package com.kmu.gameplay.entity;

/** 登录用户，对应 gameplayorder.sys_user */
public class User {

    private Integer id;
    private String username;
    private String nickname;
    private Integer role;
    /** 密码散列：只在 Service 内部比对用，任何 JSP 都不渲染它 */
    private String passwordHash;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRoleText() {
        return role != null && role == 1 ? "管理员" : "普通用户";
    }
}
