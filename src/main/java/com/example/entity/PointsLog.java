package com.example.entity;

/**
 * 积分流水实体，对应表 t_points_log
 */
public class PointsLog {
    private Integer id;
    private Integer memberId;   // 会员
    private Integer orderId;    // 关联订单（可为空）
    private Integer change;     // 变动值（+获得 / -消费）
    private Integer balance;    // 变动后余额
    private String remark;      // 备注
    private String createTime;  // 时间

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getMemberId() { return memberId; }
    public void setMemberId(Integer memberId) { this.memberId = memberId; }

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }

    public Integer getChange() { return change; }
    public void setChange(Integer change) { this.change = change; }

    public Integer getBalance() { return balance; }
    public void setBalance(Integer balance) { this.balance = balance; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
