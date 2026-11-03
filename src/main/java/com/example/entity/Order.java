package com.example.entity;

/**
 * 订单主表实体，对应表 t_order
 */
public class Order {
    private Integer id;
    private Integer memberId;     // 下单会员
    private double total;         // 订单总额
    private Integer deductPoints; // 抵扣使用的积分
    private double payAmount;     // 实付金额
    private Integer earnPoints;   // 本单获得积分
    private String status;        // PAID 已支付 / MAKING 制作中 / DONE 已完成
    private String createTime;    // 下单时间

    /** 页面显示用（联合查询填充，不对应表字段） */
    private String memberPhone;   // 下单会员手机号

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getMemberId() { return memberId; }
    public void setMemberId(Integer memberId) { this.memberId = memberId; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public Integer getDeductPoints() { return deductPoints; }
    public void setDeductPoints(Integer deductPoints) { this.deductPoints = deductPoints; }

    public double getPayAmount() { return payAmount; }
    public void setPayAmount(double payAmount) { this.payAmount = payAmount; }

    public Integer getEarnPoints() { return earnPoints; }
    public void setEarnPoints(Integer earnPoints) { this.earnPoints = earnPoints; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    public String getMemberPhone() { return memberPhone; }
    public void setMemberPhone(String memberPhone) { this.memberPhone = memberPhone; }
}
