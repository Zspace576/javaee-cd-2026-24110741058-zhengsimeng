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
 * 只负责 SQL 与结果映射；下单的事务编排与业务判断在 {@code com.example.service.OrderService}
 * 事务内的 SQL 方法统一接收外部 {@link Connection}，由 Service 控制提交/回滚
 */
public class OrderDao {

    /** 查询一张团购券包含的杯数（团购原价杯数），用于把杯数换算成券数 */
    public int findDealCups(Connection conn, int dealId) throws SQLException {
        String sql = "SELECT original_qty FROM t_group_deal WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dealId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** 扣减团购券库存：status=1 且 stock>=券数 才扣，返回受影响行数 */
    public int deductDealStock(Connection conn, int dealId, int coupons) throws SQLException {
        String sql = "UPDATE t_group_deal SET stock = stock - ? WHERE id = ? AND status = 1 AND stock >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, coupons);
            ps.setInt(2, dealId);
            ps.setInt(3, coupons);
            return ps.executeUpdate();
        }
    }

    /** 扣减饮品库存：stock>=杯数 才扣，返回受影响行数 */
    public int deductDrinkStock(Connection conn, int drinkId, int cups) throws SQLException {
        String sql = "UPDATE t_drink SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cups);
            ps.setInt(2, drinkId);
            ps.setInt(3, cups);
            return ps.executeUpdate();
        }
    }

    /** 插入订单主表，返回自增订单 ID */
    public int insertOrder(Connection conn, Order order) throws SQLException {
        String sql = "INSERT INTO t_order(member_id, total, deduct_points, pay_amount, earn_points, status) "
                + "VALUES(?, ?, ?, ?, ?, 'PAID')";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getMemberId());
            ps.setDouble(2, order.getTotal());
            ps.setInt(3, order.getDeductPoints());
            ps.setDouble(4, order.getPayAmount());
            ps.setInt(5, order.getEarnPoints());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        }
    }

    /** 批量插入订单明细（deal_id 标记该项来自团购） */
    public void insertItems(Connection conn, int orderId, List<OrderItem> items) throws SQLException {
        String sql = "INSERT INTO t_order_item(order_id, drink_id, spec, quantity, subtotal, deal_id) "
                + "VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (OrderItem item : items) {
                ps.setInt(1, orderId);
                ps.setInt(2, item.getDrinkId());
                ps.setString(3, item.getSpec());
                ps.setInt(4, item.getQuantity());
                ps.setDouble(5, item.getSubtotal());
                if (item.getDealId() == null) {
                    ps.setNull(6, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(6, item.getDealId());
                }
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** 查询会员当前积分余额 */
    public int findPoints(Connection conn, int memberId) throws SQLException {
        String sql = "SELECT points FROM t_member WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** 扣减抵扣积分：points>=抵扣数 才扣，返回受影响行数 */
    public int deductPoints(Connection conn, int memberId, int points) throws SQLException {
        String sql = "UPDATE t_member SET points = points - ? WHERE id = ? AND points >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, points);
            ps.setInt(2, memberId);
            ps.setInt(3, points);
            return ps.executeUpdate();
        }
    }

    /** 增加消费获得积分 */
    public void addPoints(Connection conn, int memberId, int points) throws SQLException {
        String sql = "UPDATE t_member SET points = points + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, points);
            ps.setInt(2, memberId);
            ps.executeUpdate();
        }
    }

    /** 写一条积分流水（orderId 为空表示与订单无关） */
    public void insertPointsLog(Connection conn, int memberId, Integer orderId,
                                int change, int balance, String remark) throws SQLException {
        String sql = "INSERT INTO t_points_log(member_id, order_id, `change`, balance, remark) VALUES(?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            if (orderId != null && orderId > 0) {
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
                int dealId = rs.getInt("deal_id");
                if (!rs.wasNull()) {
                    item.setDealId(dealId);
                }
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
