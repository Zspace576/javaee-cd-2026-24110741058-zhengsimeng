package com.example.action;

import com.example.entity.Member;
import com.example.entity.Order;
import com.example.entity.OrderItem;
import com.example.entity.PointsLog;
import com.example.service.MemberService;
import com.example.service.OrderService;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.List;
import java.util.Map;

/**
 * 订单模块：确认订单 -> 提交（事务） -> 我的订单
 * 积分换算、下单编排、状态规则均在 OrderService，本类只做参数绑定与结果页选择
 */
public class OrderAction extends ActionSupport {

    private Integer usePoints;      // 用户选择使用的抵扣积分
    private Integer orderId;        // 订单号（成功页/明细用）

    // 页面显示数据
    private List<OrderItem> cart;   // 确认页的购物车
    private double total;           // 合计金额
    private List<Order> orders;     // 我的订单列表
    private Order order;            // 单个订单（成功页）
    private List<OrderItem> items;  // 订单明细
    private List<PointsLog> logs;   // 积分流水
    private String msg;

    private final OrderService orderService = new OrderService();
    private final MemberService memberService = new MemberService();

    /** 确认订单页 */
    public String confirm() {
        cart = currentCart();
        if (cart == null || cart.isEmpty()) {
            msg = "购物车为空";
            return ERROR;
        }
        total = orderService.total(cart);
        return SUCCESS;
    }

    /** 提交订单（核心事务） */
    public String submit() {
        cart = currentCart();
        if (cart == null || cart.isEmpty()) {
            msg = "购物车为空";
            return ERROR;
        }
        Member member = currentMember();
        OrderService.CheckoutResult result = orderService.checkout(member.getId(), cart, usePoints);
        if (!result.isSuccess()) {
            msg = result.getMessage();
            return ERROR;
        }
        // 下单成功：清空购物车，刷新 Session 中的会员积分
        cart.clear();
        ActionContext.getContext().getSession().put("member", result.getMember());
        this.order = result.getOrder();
        this.items = result.getItems();
        return SUCCESS;
    }

    /** 我的订单 */
    public String myOrders() {
        orders = orderService.listByMember(currentMember().getId());
        return SUCCESS;
    }

    /** 订单详情（只能查看自己的订单，防止改 orderId 越权） */
    public String detail() {
        Member member = currentMember();
        OrderService.OrderDetail view = orderService.loadOwnedDetail(orderId, member.getId());
        if (!view.isFound()) {
            msg = view.getMessage();
            return ERROR;
        }
        order = view.getOrder();
        items = view.getItems();
        return SUCCESS;
    }

    /** 我的积分（流水） */
    public String myPoints() {
        Member member = memberService.refresh(currentMember().getId());
        ActionContext.getContext().getSession().put("member", member);   // 同步最新积分
        logs = orderService.pointsLogs(member.getId());
        return SUCCESS;
    }

    @SuppressWarnings("unchecked")
    private List<OrderItem> currentCart() {
        Map<String, Object> session = ActionContext.getContext().getSession();
        return (List<OrderItem>) session.get("cart");
    }

    private Member currentMember() {
        return (Member) ActionContext.getContext().getSession().get("member");
    }

    public Integer getUsePoints() { return usePoints; }
    public void setUsePoints(Integer usePoints) { this.usePoints = usePoints; }

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }

    public List<OrderItem> getCart() { return cart; }
    public double getTotal() { return total; }
    public List<Order> getOrders() { return orders; }
    public Order getOrder() { return order; }
    public List<OrderItem> getItems() { return items; }
    public List<PointsLog> getLogs() { return logs; }
    public String getMsg() { return msg; }
}
