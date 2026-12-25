package com.example.entity;

/**
 * 订单明细实体，对应表 t_order_item
 */
public class OrderItem {
    private Integer id;
    private Integer orderId;    // 所属订单
    private Integer drinkId;    // 饮品
    private String spec;        // 规格（杯型/甜度/冰量）
    private Integer quantity;   // 数量（杯数；团购项为团购杯数合计）
    private double subtotal;    // 小计金额
    private Integer dealId;     // 团购活动ID，为空表示普通点单

    /** 页面显示用（联合查询填充，不对应表字段） */
    private String drinkName;   // 饮品名称

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }

    public Integer getDrinkId() { return drinkId; }
    public void setDrinkId(Integer drinkId) { this.drinkId = drinkId; }

    public String getSpec() { return spec; }
    public void setSpec(String spec) { this.spec = spec; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public Integer getDealId() { return dealId; }
    public void setDealId(Integer dealId) { this.dealId = dealId; }

    public String getDrinkName() { return drinkName; }
    public void setDrinkName(String drinkName) { this.drinkName = drinkName; }
}
