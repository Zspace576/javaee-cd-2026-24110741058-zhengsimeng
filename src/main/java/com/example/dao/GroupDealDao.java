package com.example.dao;

import com.example.entity.GroupDeal;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 团购活动 DAO，对应表 t_group_deal
 */
public class GroupDealDao {

    /** 查询全部上架团购（含饮品名） */
    public List<GroupDeal> findAvailable() {
        String sql = "SELECT g.*, d.name AS drink_name FROM t_group_deal g "
                + "JOIN t_drink d ON g.drink_id = d.id WHERE g.status = 1 ORDER BY g.save_amount DESC";
        return query(sql);
    }

    /** 查询全部团购（管理端） */
    public List<GroupDeal> findAll() {
        String sql = "SELECT g.*, d.name AS drink_name FROM t_group_deal g "
                + "JOIN t_drink d ON g.drink_id = d.id ORDER BY g.id DESC";
        return query(sql);
    }

    public GroupDeal findById(int id) {
        String sql = "SELECT g.*, d.name AS drink_name FROM t_group_deal g "
                + "JOIN t_drink d ON g.drink_id = d.id WHERE g.id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("查询团购失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 管理端：新增团购活动，返回自增主键；失败返回 -1 */
    public int insert(GroupDeal g) {
        String sql = "INSERT INTO t_group_deal(name, drink_id, cup_type, original_qty, group_price, "
                + "save_amount, stock, status, image) VALUES(?, ?, ?, ?, ?, ?, ?, 1, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, g.getName());
            ps.setInt(2, g.getDrinkId());
            ps.setString(3, g.getCupType());
            ps.setInt(4, g.getOriginalQty());
            ps.setDouble(5, g.getGroupPrice());
            ps.setDouble(6, g.getSaveAmount());
            ps.setInt(7, g.getStock());
            ps.setString(8, g.getImage());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        } catch (SQLException e) {
            throw new RuntimeException("新增团购失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /** 扣减团购券库存（下单时调用） */
    public int deductStock(int id, int qty) {
        String sql = "UPDATE t_group_deal SET stock = stock - ? WHERE id = ? AND stock >= ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, qty);
            ps.setInt(2, id);
            ps.setInt(3, qty);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("扣减团购库存失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    private List<GroupDeal> query(String sql) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            List<GroupDeal> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询团购失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    private GroupDeal mapRow(ResultSet rs) throws SQLException {
        GroupDeal g = new GroupDeal();
        g.setId(rs.getInt("id"));
        g.setName(rs.getString("name"));
        g.setDrinkId(rs.getInt("drink_id"));
        g.setCupType(rs.getString("cup_type"));
        g.setOriginalQty(rs.getInt("original_qty"));
        g.setGroupPrice(rs.getDouble("group_price"));
        g.setSaveAmount(rs.getDouble("save_amount"));
        g.setStock(rs.getInt("stock"));
        g.setStatus(rs.getInt("status"));
        g.setImage(rs.getString("image"));
        g.setCreateTime(String.valueOf(rs.getTimestamp("create_time")));
        g.setDrinkName(rs.getString("drink_name"));
        return g;
    }
}
