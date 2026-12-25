package com.example.action;

import com.example.entity.Drink;
import com.example.entity.GroupDeal;
import com.example.entity.OrderItem;
import com.example.service.CartService;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 购物车（存 Session，项复用 OrderItem 实体）
 * 支持两种入车来源：普通点单（按杯计价）与团购券（按券计价，dealId 非空）
 * 业务规则在 CartService，本类只做参数绑定、Session 读写与结果页选择
 */
public class CartAction extends ActionSupport {

    private Integer drinkId;    // 选规格页带入
    private Integer id;         // drink_detail?id=
    private Integer dealId;     // 团购活动ID（从菜单团购专区进入时带入）
    private String cup;         // 规格：杯型 M / L
    private String sweet;       // 规格：甜度
    private String ice;         // 规格：冰量
    private Integer quantity;   // 数量（普通点单=杯数；团购=券数）
    private Integer index;      // 移除购物车项用

    // 页面显示数据
    private Drink drink;
    private GroupDeal deal;     // 团购详情（团购入口时非空）
    private List<OrderItem> cart;
    private String msg;

    private final CartService cartService = new CartService();

    /** 选规格页（饮品详情）；带 dealId 时展示团购购买信息 */
    public String detail() {
        CartService.DetailView view = cartService.loadDetail(id, dealId);
        if (!view.isSuccess()) {
            msg = view.getMessage();
            return ERROR;
        }
        drink = view.getDrink();
        deal = view.getDeal();
        return SUCCESS;
    }

    /** 加入购物车 */
    public String add() {
        CartService.CartResult result = cartService.addItem(
                fetchCart(), drinkId, dealId, cup, sweet, ice, quantity);
        if (!result.isSuccess()) {
            msg = result.getMessage();
            return ERROR;
        }
        return SUCCESS;
    }

    /** 购物车页面 */
    public String list() {
        cart = fetchCart();
        return SUCCESS;
    }

    /** 移除购物车项（按索引） */
    public String remove() {
        cartService.removeAt(fetchCart(), index);
        return SUCCESS;
    }

    /** 清空购物车 */
    public String clear() {
        cartService.clear(fetchCart());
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

    public Integer getDrinkId() { return drinkId; }
    public void setDrinkId(Integer drinkId) { this.drinkId = drinkId; }

    public Integer getDealId() { return dealId; }
    public void setDealId(Integer dealId) { this.dealId = dealId; }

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
    public GroupDeal getDeal() { return deal; }
    public List<OrderItem> getCart() { return cart; }
    public String getMsg() { return msg; }
}
