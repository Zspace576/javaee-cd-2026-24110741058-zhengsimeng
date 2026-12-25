package com.example.entity;

/**
 * 会员实体，对应表 t_member
 */
public class Member {
    private Integer id;
    private String phone;       // 手机号（登录账号）
    private String password;    // 密码（PBKDF2-SHA256 加盐哈希；旧数据可能仍是 MD5）
    private String nickname;    // 昵称
    private Integer points;     // 积分余额
    private String role;        // member 会员 / admin 管理员
    private Integer status;     // 1 正常 / 0 禁用
    private String createTime;  // 注册时间

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
