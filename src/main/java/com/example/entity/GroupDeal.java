package com.example.entity;

/**
 * 团购活动实体，对应表 t_group_deal
 */
public class GroupDeal {
    private Integer id;
    private String name;
    private Integer drinkId;
    private String cupType;       // M / L
    private Integer originalQty;  // 原价按 N 杯计算
    private double groupPrice;    // 团购价
    private double saveAmount;    // 省多少钱
    private Integer stock;
    private Integer status;       // 1上架 0下架
    private String image;
    private String createTime;

    /** 联表取饮品名（不对应表字段） */
    private String drinkName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getDrinkId() { return drinkId; }
    public void setDrinkId(Integer drinkId) { this.drinkId = drinkId; }
    public String getCupType() { return cupType; }
    public void setCupType(String cupType) { this.cupType = cupType; }
    public Integer getOriginalQty() { return originalQty; }
    public void setOriginalQty(Integer originalQty) { this.originalQty = originalQty; }
    public double getGroupPrice() { return groupPrice; }
    public void setGroupPrice(double groupPrice) { this.groupPrice = groupPrice; }
    public double getSaveAmount() { return saveAmount; }
    public void setSaveAmount(double saveAmount) { this.saveAmount = saveAmount; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
    public String getDrinkName() { return drinkName; }
    public void setDrinkName(String drinkName) { this.drinkName = drinkName; }
}
