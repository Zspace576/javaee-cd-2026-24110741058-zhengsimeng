package com.example.action;

import com.example.dao.MemberDao;
import com.example.dao.OrderDao;
import com.example.dao.PointsLogDao;
import com.example.entity.Member;
import com.example.entity.Order;
import com.example.entity.OrderItem;
import com.example.entity.PointsLog;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.List;
import java.util.Map;

/**
 * 订单模块：确认订单 -> 提交（事务） -> 我的订单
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

    private final OrderDao orderDao = new OrderDao();
    private final MemberDao memberDao = new MemberDao();
    private final PointsLogDao pointsLogDao = new PointsLogDao();

    /** 确认订单页 */
    public String confirm() {
        Map<String, Object> session = ActionContext.getContext().getSession();
        cart = (List<OrderItem>) session.get("cart");
        if (cart == null || cart.isEmpty()) {
            msg = "购物车为空";
            return ERROR;
        }
        for (OrderItem item : cart) {
            total += item.getSubtotal();
        }
        return SUCCESS;
    }

    /** 提交订单（核心事务） */
    @SuppressWarnings("unchecked")
    public String submit() {
        Map<String, Object> session = ActionContext.getContext().getSession();
        cart = (List<OrderItem>) session.get("cart");
        if (cart == null || cart.isEmpty()) {
            msg = "购物车为空";
            return ERROR;
        }

        Member member = (Member) session.get("member");
        // 重新查库取最新积分（Session 里的可能是旧值）
        member = memberDao.findById(member.getId());

        double total = 0;
        for (OrderItem item : cart) {
            total += item.getSubtotal();
        }

        // 积分抵扣校验：不能超过余额，抵扣价值不能超过订单总额（100 分 = 1 元）
        int deduct = (usePoints == null || usePoints < 0) ? 0 : usePoints;
        if (deduct > member.getPoints()) {
            deduct = member.getPoints();
        }
        int maxDeduct = (int) (total * 100);
        if (deduct > maxDeduct) {
            deduct = maxDeduct;
        }
        double payAmount = total - deduct / 100.0;
        int earnPoints = (int) payAmount;   // 实付 1 元 = 1 积分

        // 组装订单
        Order order = new Order();
        order.setMemberId(member.getId());
        order.setTotal(total);
        order.setDeductPoints(deduct);
        order.setPayAmount(payAmount);
        order.setEarnPoints(earnPoints);

        int result = orderDao.placeOrder(order, cart);
        if (result == OrderDao.FAIL_STOCK) {
            msg = "库存不足，下单失败，请调整购物车后重试";
            return ERROR;
        }
        if (result == OrderDao.FAIL_POINTS) {
            msg = "积分不足，下单失败";
            return ERROR;
        }

        // 下单成功：清空购物车，刷新 Session 中的会员积分
        cart.clear();
        Member latest = memberDao.findById(member.getId());
        session.put("member", latest);
        this.order = orderDao.findById(result);
        this.items = orderDao.findItems(result);
        return SUCCESS;
    }

    /** 我的订单 */
    public String myOrders() {
        Map<String, Object> session = ActionContext.getContext().getSession();
        Member member = (Member) session.get("member");
        orders = orderDao.findByMember(member.getId());
        return SUCCESS;
    }

    /** 订单详情（只能查看自己的订单，防止改 orderId 越权） */
    public String detail() {
        Map<String, Object> session = ActionContext.getContext().getSession();
        Member member = (Member) session.get("member");
        order = orderId == null ? null : orderDao.findById(orderId);
        if (order == null || member == null || order.getMemberId() != member.getId()) {
            msg = "订单不存在或无权查看";
            return ERROR;
        }
        items = orderDao.findItems(orderId);
        return SUCCESS;
    }

    /** 我的积分（流水） */
    public String myPoints() {
        Map<String, Object> session = ActionContext.getContext().getSession();
        Member member = (Member) session.get("member");
        member = memberDao.findById(member.getId());
        session.put("member", member);   // 同步最新积分
        logs = pointsLogDao.findByMember(member.getId());
        return SUCCESS;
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
