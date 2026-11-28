package com.example.dao;

import com.example.entity.Order;
import com.example.entity.OrderItem;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单 DAO，对应表 t_order / t_order_item
 * 下单使用事务：扣库存 -> 订单 -> 明细 -> 积分，任一步失败整体回滚
 */
public class OrderDao {

    /** 下单返回码：库存不足 */
    public static final int FAIL_STOCK = -1;
    /** 下单返回码：积分不足 */
    public static final int FAIL_POINTS = -2;

    /**
     * 下单（事务方法）
     * 流程：扣库存 -> 插订单 -> 插明细 -> 扣抵扣积分 -> 加消费积分 -> 写积分流水
     *
     * @return 成功返回订单ID；失败返回 FAIL_STOCK / FAIL_POINTS
     */
    public int placeOrder(Order order, List<OrderItem> items) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 扣库存（stock >= quantity 才扣，不足即回滚）
            String deductSql = "UPDATE t_drink SET stock = stock - ? WHERE id = ? AND stock >= ?";
            try (PreparedStatement ps = conn.prepareStatement(deductSql)) {
                for (OrderItem item : items) {
                    ps.setInt(1, item.getQuantity());
                    ps.setInt(2, item.getDrinkId());
                    ps.setInt(3, item.getQuantity());
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return FAIL_STOCK;
                    }
                }
            }

            // 2. 插入订单主表
            int orderId;
            String orderSql = "INSERT INTO t_order(member_id, total, deduct_points, pay_amount, earn_points, status) "
                    + "VALUES(?, ?, ?, ?, ?, 'PAID')";
            try (PreparedStatement ps = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, order.getMemberId());
                ps.setDouble(2, order.getTotal());
                ps.setInt(3, order.getDeductPoints());
                ps.setDouble(4, order.getPayAmount());
                ps.setInt(5, order.getEarnPoints());
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                orderId = rs.getInt(1);
            }

            // 3. 插入订单明细
            String itemSql = "INSERT INTO t_order_item(order_id, drink_id, spec, quantity, subtotal) VALUES(?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                for (OrderItem item : items) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, item.getDrinkId());
                    ps.setString(3, item.getSpec());
                    ps.setInt(4, item.getQuantity());
                    ps.setDouble(5, item.getSubtotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // 查询当前积分余额
            int balance = queryPoints(conn, order.getMemberId());

            // 4. 扣抵扣积分
            if (order.getDeductPoints() > 0) {
                String useSql = "UPDATE t_member SET points = points - ? WHERE id = ? AND points >= ?";
                try (PreparedStatement ps = conn.prepareStatement(useSql)) {
                    ps.setInt(1, order.getDeductPoints());
                    ps.setInt(2, order.getMemberId());
                    ps.setInt(3, order.getDeductPoints());
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return FAIL_POINTS;
                    }
                }
                balance -= order.getDeductPoints();
                insertPointsLog(conn, order.getMemberId(), orderId,
                        -order.getDeductPoints(), balance, "订单 #" + orderId + " 积分抵扣");
            }

            // 5. 消费获得积分（实付 1 元 = 1 分）
            if (order.getEarnPoints() > 0) {
                String earnSql = "UPDATE t_member SET points = points + ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(earnSql)) {
                    ps.setInt(1, order.getEarnPoints());
                    ps.setInt(2, order.getMemberId());
                    ps.executeUpdate();
                }
                balance += order.getEarnPoints();
                insertPointsLog(conn, order.getMemberId(), orderId,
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

    /** 查询会员当前积分 */
    private int queryPoints(Connection conn, int memberId) throws SQLException {
        String sql = "SELECT points FROM t_member WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** 写积分流水 */
    private void insertPointsLog(Connection conn, int memberId, int orderId,
                                 int change, int balance, String remark) throws SQLException {
        String sql = "INSERT INTO t_points_log(member_id, order_id, `change`, balance, remark) VALUES(?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            if (orderId > 0) {
                ps.setInt(2, orderId);
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setInt(3, change);
            ps.setInt(4, balance);
            ps.setString(5, remark);
            ps.executeUpdate();
        }
    }

    /** 查询会员的订单列表（我的订单） */
    public List<Order> findByMember(int memberId) {
        return queryOrders("SELECT o.*, m.phone AS member_phone FROM t_order o "
                + "JOIN t_member m ON o.member_id = m.id "
                + "WHERE o.member_id = ? ORDER BY o.id DESC", memberId);
    }

    /** 管理端：全部订单列表 */
    public List<Order> findAll() {
        return queryOrders("SELECT o.*, m.phone AS member_phone FROM t_order o "
                + "JOIN t_member m ON o.member_id = m.id ORDER BY o.id DESC", null);
    }

    private List<Order> queryOrders(String sql, Integer memberId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            if (memberId != null) {
                ps.setInt(1, memberId);
            }
            rs = ps.executeQuery();
            List<Order> list = new ArrayList<>();
            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getInt("id"));
                o.setMemberId(rs.getInt("member_id"));
                o.setTotal(rs.getDouble("total"));
                o.setDeductPoints(rs.getInt("deduct_points"));
                o.setPayAmount(rs.getDouble("pay_amount"));
                o.setEarnPoints(rs.getInt("earn_points"));
                o.setStatus(rs.getString("status"));
                o.setCreateTime(String.valueOf(rs.getTimestamp("create_time")));
                o.setMemberPhone(rs.getString("member_phone"));
                list.add(o);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询订单失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 按主键查询订单 */
    public Order findById(int id) {
        List<Order> list = queryOrders(
                "SELECT o.*, m.phone AS member_phone FROM t_order o "
                        + "JOIN t_member m ON o.member_id = m.id WHERE o.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 查询订单明细（联表取饮品名） */
    public List<OrderItem> findItems(int orderId) {
        String sql = "SELECT i.*, d.name AS drink_name FROM t_order_item i "
                + "JOIN t_drink d ON i.drink_id = d.id WHERE i.order_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, orderId);
            rs = ps.executeQuery();
            List<OrderItem> list = new ArrayList<>();
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setId(rs.getInt("id"));
                item.setOrderId(rs.getInt("order_id"));
                item.setDrinkId(rs.getInt("drink_id"));
                item.setSpec(rs.getString("spec"));
                item.setQuantity(rs.getInt("quantity"));
                item.setSubtotal(rs.getDouble("subtotal"));
                item.setDrinkName(rs.getString("drink_name"));
                list.add(item);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询订单明细失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 管理端：按“期望的当前状态”更新订单状态（PAID -> MAKING -> DONE）
     * 用 WHERE status = ? 做乐观校验，避免两个管理员并发操作导致状态跳变
     *
     * @return 受影响行数：1 成功，0 表示状态已被他人修改
     */
    public int updateStatus(int id, String expectedStatus, String newStatus) {
        String sql = "UPDATE t_order SET status = ? WHERE id = ? AND status = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, newStatus);
            ps.setInt(2, id);
            ps.setString(3, expectedStatus);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新订单状态失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }
}
