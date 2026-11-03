package com.example.action;

import com.example.dao.DrinkDao;
import com.example.entity.Drink;
import com.example.entity.OrderItem;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 购物车（存 Session，项复用 OrderItem 实体）
 */
public class CartAction extends ActionSupport {

    private Integer drinkId;    // 选规格页带入
    private Integer id;         // drink_detail?id=
    private String cup;         // 规格：杯型 M / L
    private String sweet;       // 规格：甜度
    private String ice;         // 规格：冰量
    private Integer quantity;   // 数量
    private Integer index;      // 移除购物车项用

    // 页面显示数据
    private Drink drink;
    private List<OrderItem> cart;
    private String msg;

    private final DrinkDao drinkDao = new DrinkDao();

    /** 选规格页（饮品详情） */
    public String detail() {
        drink = drinkDao.findById(id);
        if (drink == null || drink.getStatus() == 0) {
            msg = "饮品不存在或已下架";
            return ERROR;
        }
        return SUCCESS;
    }

    /** 加入购物车 */
    public String add() {
        Drink d = drinkDao.findById(drinkId);
        if (d == null || d.getStatus() == 0) {
            msg = "饮品不存在或已下架";
            return ERROR;
        }
        int qty = (quantity == null || quantity < 1) ? 1 : quantity;
        // 大杯加 3 元
        double unit = "L".equals(cup) ? d.getPrice() + 3 : d.getPrice();

        OrderItem item = new OrderItem();
        item.setDrinkId(d.getId());
        item.setSpec(String.format("%s杯 / %s / %s",
                "L".equals(cup) ? "大" : "中", defaultOf(sweet, "正常糖"), defaultOf(ice, "正常冰")));
        item.setQuantity(qty);
        item.setSubtotal(unit * qty);
        item.setDrinkName(d.getName());

        fetchCart().add(item);
        return SUCCESS;
    }

    /** 购物车页面 */
    public String list() {
        cart = fetchCart();
        return SUCCESS;
    }

    /** 移除购物车项（按索引） */
    public String remove() {
        List<OrderItem> c = fetchCart();
        if (index != null && index >= 0 && index < c.size()) {
            c.remove(index.intValue());
        }
        return SUCCESS;
    }

    /** 清空购物车 */
    public String clear() {
        fetchCart().clear();
        return SUCCESS;
    }

    /** 从 Session 取购物车（懒加载） */
    @SuppressWarnings("unchecked")
    private List<OrderItem> fetchCart() {
        Map<String, Object> session = ActionContext.getContext().getSession();
        List<OrderItem> c = (List<OrderItem>) session.get("cart");
        if (c == null) {
            c = new ArrayList<>();
            session.put("cart", c);
        }
        return c;
    }

    private String defaultOf(String value, String def) {
        return (value == null || value.trim().isEmpty()) ? def : value;
    }

    public Integer getDrinkId() { return drinkId; }
    public void setDrinkId(Integer drinkId) { this.drinkId = drinkId; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getCup() { return cup; }
    public void setCup(String cup) { this.cup = cup; }

    public String getSweet() { return sweet; }
    public void setSweet(String sweet) { this.sweet = sweet; }

    public String getIce() { return ice; }
    public void setIce(String ice) { this.ice = ice; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Integer getIndex() { return index; }
    public void setIndex(Integer index) { this.index = index; }

    public Drink getDrink() { return drink; }
    public List<OrderItem> getCart() { return cart; }
    public String getMsg() { return msg; }
}
