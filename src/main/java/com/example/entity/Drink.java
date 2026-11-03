package com.example.entity;

/**
 * 饮品实体，对应表 t_drink
 * 注：教学项目金额用 double 简化，生产环境应使用 BigDecimal
 */
public class Drink {
    private Integer id;
    private Integer categoryId; // 所属分类
    private String name;        // 饮品名称
    private double price;       // 单价（元）
    private String image;       // 图片路径
    private Integer stock;      // 库存（杯）
    private double discountRate;// 折扣率（1=原价，0.8=8折）
    private Integer status;     // 1 上架 / 0 下架

    /** 页面上显示分类名称用（联合查询填充，不对应表字段） */
    private String categoryName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public double getDiscountRate() { return discountRate; }
    public void setDiscountRate(double discountRate) { this.discountRate = discountRate; }

    /** 实际售卖价（原价 x 折扣率） */
    public double getActualPrice() {
        return Math.round(price * discountRate * 100.0) / 100.0;
    }

    /** 是否在打折 */
    public boolean isOnSale() { return discountRate < 1.0; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
}
