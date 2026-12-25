package com.example.service;

import com.example.dao.MemberDao;
import com.example.dao.OrderDao;
import com.example.dao.PointsLogDao;
import com.example.entity.Member;
import com.example.entity.Order;
import com.example.entity.OrderItem;
import com.example.entity.PointsLog;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 订单服务
 * 收拢：下单编排（团购券扣减 → 饮品库存扣减 → 建单 → 写明细 → 积分与流水）、
 * 积分抵扣换算与上限、下单失败语义、订单状态流转规则
 * 事务边界在本类：DAO 只提供接收 Connection 的 SQL 方法
 */
public class OrderService {

    /** 下单返回码：库存不足 */
    public static final int FAIL_STOCK = -1;
    /** 下单返回码：积分不足 */
    public static final int FAIL_POINTS = -2;
    /** 下单返回码：团购券库存不足或团购已下架 */
    public static final int FAIL_DEAL = -3;

    /** 积分抵扣比例：100 积分 = 1 元 */
    private static final int POINTS_PER_YUAN = 100;

    private final CartService cartService;
    private final OrderDao orderDao;
    private final MemberDao memberDao;
    private final PointsLogDao pointsLogDao;
    private final AdminLogService adminLogService;

    public OrderService() {
        this(new CartService(), new OrderDao(), new MemberDao(), new PointsLogDao(), new AdminLogService());
    }

    public OrderService(CartService cartService, OrderDao orderDao, MemberDao memberDao,
                        PointsLogDao pointsLogDao, AdminLogService adminLogService) {
        this.cartService = cartService;
        this.orderDao = orderDao;
        this.memberDao = memberDao;
        this.pointsLogDao = pointsLogDao;
        this.adminLogService = adminLogService;
    }

    /** 订单金额合计 */
    public double total(List<OrderItem> items) {
        return cartService.total(items);
    }

    /**
     * 计算本次可用抵扣积分：下限 0、上限为会员余额，且抵扣价值不超过订单总额
     */
    public int deductPoints(double total, Integer usePoints, int balance) {
        int deduct = (usePoints == null || usePoints < 0) ? 0 : usePoints;
        if (deduct > balance) {
            deduct = balance;
        }
        int maxDeduct = (int) (total * POINTS_PER_YUAN);
        if (deduct > maxDeduct) {
            deduct = maxDeduct;
        }
        return deduct;
    }

    /**
     * 提交订单：换算抵扣与获得积分后执行下单事务
     *
     * @return 成功返回订单与明细（含刷新后的会员），失败返回业务码与提示文案
     */
    public CheckoutResult checkout(int memberId, List<OrderItem> items, Integer usePoints) {
        Member member = memberDao.findById(memberId);
        if (member == null) {
            throw new IllegalStateException("会员不存在: " + memberId);
        }
        double total = total(items);
        int deduct = deductPoints(total, usePoints, member.getPoints());
        double payAmount = total - deduct / (double) POINTS_PER_YUAN;
        int earnPoints = (int) payAmount;   // 实付 1 元 = 1 积分

        Order order = new Order();
        order.setMemberId(memberId);
        order.setTotal(total);
        order.setDeductPoints(deduct);
        order.setPayAmount(payAmount);
        order.setEarnPoints(earnPoints);

        int code = placeOrder(order, items);
        if (code <= 0) {
            return CheckoutResult.failure(code);
        }
        return CheckoutResult.success(orderDao.findById(code), orderDao.findItems(code),
                memberDao.findById(memberId));
    }

    /**
     * 下单事务：团购券扣减 → 饮品库存扣减 → 建单 → 写明细 → 扣抵扣积分 → 加消费积分 → 写流水
     * 任一步失败整体回滚，并返回对应业务码
     */
    private int placeOrder(Order order, List<OrderItem> items) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 团购项先扣团购券库存（券数 = 杯数 ÷ 每券杯数），保证团购超卖也被拦截
            for (OrderItem item : items) {
                if (item.getDealId() == null) {
                    continue;
                }
                int perCoupon = orderDao.findDealCups(conn, item.getDealId());
                int quantity = item.getQuantity() == null ? 0 : item.getQuantity();
                if (perCoupon <= 0 || quantity <= 0 || quantity % perCoupon != 0) {
                    conn.rollback();
                    return FAIL_DEAL;
                }
                int coupons = quantity / perCoupon;
                if (orderDao.deductDealStock(conn, item.getDealId(), coupons) == 0) {
                    conn.rollback();
                    return FAIL_DEAL;
                }
            }

            // 2. 扣饮品库存（stock >= 杯数 才扣，不足即回滚）
            for (OrderItem item : items) {
                if (orderDao.deductDrinkStock(conn, item.getDrinkId(), item.getQuantity()) == 0) {
                    conn.rollback();
                    return FAIL_STOCK;
                }
            }

            // 3. 订单主表 + 4. 订单明细
            int orderId = orderDao.insertOrder(conn, order);
            orderDao.insertItems(conn, orderId, items);

            int balance = orderDao.findPoints(conn, order.getMemberId());

            // 5. 扣抵扣积分
            if (order.getDeductPoints() > 0) {
                if (orderDao.deductPoints(conn, order.getMemberId(), order.getDeductPoints()) == 0) {
                    conn.rollback();
                    return FAIL_POINTS;
                }
                balance -= order.getDeductPoints();
                orderDao.insertPointsLog(conn, order.getMemberId(), orderId,
                        -order.getDeductPoints(), balance, "订单 #" + orderId + " 积分抵扣");
            }

            // 6. 消费获得积分
            if (order.getEarnPoints() > 0) {
                orderDao.addPoints(conn, order.getMemberId(), order.getEarnPoints());
                balance += order.getEarnPoints();
                orderDao.insertPointsLog(conn, order.getMemberId(), orderId,
                        order.getEarnPoints(), balance, "订单 #" + orderId + " 消费获得");
            }

            conn.commit();
            return orderId;
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) { }
            }
            throw new RuntimeException("下单失败", e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) { }
            }
        }
    }

    /** 我的订单 */
    public List<Order> listByMember(int memberId) {
        return orderDao.findByMember(memberId);
    }

    /** 管理端：全部订单 */
    public List<Order> listAll() {
        return orderDao.findAll();
    }

    /** 订单详情：只允许查看自己的订单，防止改 orderId 越权 */
    public OrderDetail loadOwnedDetail(Integer orderId, int memberId) {
        Order order = orderId == null ? null : orderDao.findById(orderId);
        if (order == null || order.getMemberId() == null || order.getMemberId() != memberId) {
            return OrderDetail.notFound("订单不存在或无权查看");
        }
        return OrderDetail.found(order, orderDao.findItems(orderId));
    }

    /** 会员积分流水 */
    public List<PointsLog> pointsLogs(int memberId) {
        return pointsLogDao.findByMember(memberId);
    }

    /**
     * 管理端：订单状态流转 PAID → MAKING → DONE
     * 条件更新（WHERE status = 当前状态）保证并发下只有第一个操作生效
     */
    public StatusResult advanceStatus(Integer orderId, Member operator, String ip) {
        if (orderId == null) {
            return StatusResult.failure("订单不存在");
        }
        Order order = orderDao.findById(orderId);
        if (order == null) {
            return StatusResult.failure("订单不存在");
        }
        String before = order.getStatus();
        String after = nextStatus(before);
        if (after.equals(before)) {
            return StatusResult.failure("订单已完成，不能再次流转");
        }
        if (orderDao.updateStatus(orderId, before, after) == 1) {
            adminLogService.record(operator, ip, "订单", "状态流转", "#" + orderId, before + "->" + after);
            return StatusResult.success();
        }
        return StatusResult.failure("订单状态已被其他管理员修改，请刷新后重试");
    }

    /** 状态流转规则：PAID → MAKING → DONE，其余保持原状态 */
    private String nextStatus(String current) {
        if ("PAID".equals(current)) {
            return "MAKING";
        }
        if ("MAKING".equals(current)) {
            return "DONE";
        }
        return current;
    }

    /** 下单结果：成功携带订单、明细与刷新后的会员；失败携带业务码与提示文案 */
    public static class CheckoutResult {
        private final int code;
        private final String message;
        private final Order order;
        private final List<OrderItem> items;
        private final Member member;

        private CheckoutResult(int code, String message, Order order, List<OrderItem> items, Member member) {
            this.code = code;
            this.message = message;
            this.order = order;
            this.items = items;
            this.member = member;
        }

        static CheckoutResult success(Order order, List<OrderItem> items, Member member) {
            return new CheckoutResult(order.getId(), null, order, items, member);
        }

        static CheckoutResult failure(int code) {
            return new CheckoutResult(code, messageOf(code), null, null, null);
        }

        private static String messageOf(int code) {
            switch (code) {
                case FAIL_STOCK:
                    return "库存不足，下单失败，请调整购物车后重试";
                case FAIL_POINTS:
                    return "积分不足，下单失败";
                case FAIL_DEAL:
                    return "团购券库存不足或活动已结束，下单失败，请重新选择";
                default:
                    return "下单失败";
            }
        }

        public boolean isSuccess() { return code > 0; }
        public int getCode() { return code; }
        public String getMessage() { return message; }
        public Order getOrder() { return order; }
        public List<OrderItem> getItems() { return items; }
        public Member getMember() { return member; }
    }

    /** 订单详情结果 */
    public static class OrderDetail {
        private final Order order;
        private final List<OrderItem> items;
        private final String message;

        private OrderDetail(Order order, List<OrderItem> items, String message) {
            this.order = order;
            this.items = items;
            this.message = message;
        }

        static OrderDetail found(Order order, List<OrderItem> items) {
            return new OrderDetail(order, items, null);
        }

        static OrderDetail notFound(String message) {
            return new OrderDetail(null, null, message);
        }

        public boolean isFound() { return order != null; }
        public Order getOrder() { return order; }
        public List<OrderItem> getItems() { return items; }
        public String getMessage() { return message; }
    }

    /** 状态流转结果 */
    public static class StatusResult {
        private final String message;

        private StatusResult(String message) {
            this.message = message;
        }

        static StatusResult success() {
            return new StatusResult(null);
        }

        static StatusResult failure(String message) {
            return new StatusResult(message);
        }

        public boolean isSuccess() { return message == null; }
        public String getMessage() { return message; }
    }
}
