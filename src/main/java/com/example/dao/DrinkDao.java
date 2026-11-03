package com.example.dao;

import com.example.entity.Drink;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 饮品 DAO，对应表 t_drink
 */
public class DrinkDao {

    /** 查询所有上架饮品（顾客端菜单，联表取分类名） */
    public List<Drink> findOnSale() {
        return query("SELECT d.*, c.name AS category_name FROM t_drink d "
                + "JOIN t_category c ON d.category_id = c.id "
                + "WHERE d.status = 1 ORDER BY c.sort, d.id", null);
    }

    /** 按分类查询上架饮品 */
    public List<Drink> findOnSaleByCategory(int categoryId) {
        return query("SELECT d.*, c.name AS category_name FROM t_drink d "
                + "JOIN t_category c ON d.category_id = c.id "
                + "WHERE d.status = 1 AND d.category_id = ? ORDER BY c.sort, d.id", categoryId);
    }

    /** 管理端：查询全部饮品（含下架） */
    public List<Drink> findAll() {
        return query("SELECT d.*, c.name AS category_name FROM t_drink d "
                + "JOIN t_category c ON d.category_id = c.id "
                + "ORDER BY c.sort, d.id", null);
    }

    private List<Drink> query(String sql, Integer categoryId) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            if (categoryId != null) {
                ps.setInt(1, categoryId);
            }
            rs = ps.executeQuery();
            List<Drink> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询饮品失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 按主键查询饮品 */
    public Drink findById(int id) {
        String sql = "SELECT d.*, c.name AS category_name FROM t_drink d "
                + "JOIN t_category c ON d.category_id = c.id WHERE d.id = ?";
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
            throw new RuntimeException("查询饮品失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 新增饮品 */
    public int insert(Drink d) {
        String sql = "INSERT INTO t_drink(category_id, name, price, stock, status) VALUES(?, ?, ?, ?, 1)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, d.getCategoryId());
            ps.setString(2, d.getName());
            ps.setDouble(3, d.getPrice());
            ps.setInt(4, d.getStock() == null ? 100 : d.getStock());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        } catch (SQLException e) {
            throw new RuntimeException("新增饮品失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /** 更新饮品信息 */
    public void update(Drink d) {
        String sql = "UPDATE t_drink SET category_id = ?, name = ?, price = ?, stock = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, d.getCategoryId());
            ps.setString(2, d.getName());
            ps.setDouble(3, d.getPrice());
            ps.setInt(4, d.getStock());
            ps.setInt(5, d.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新饮品失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /** 上/下架切换 */
    public void updateStatus(int id, int status) {
        String sql = "UPDATE t_drink SET status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新饮品状态失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /** 扣减库存（下单用）：stock >= quantity 才扣减，返回受影响行数 */
    public int deductStock(int id, int quantity) {
        String sql = "UPDATE t_drink SET stock = stock - ? WHERE id = ? AND stock >= ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, quantity);
            ps.setInt(2, id);
            ps.setInt(3, quantity);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("扣减库存失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /** 补货/修改库存（管理端） */
    public void updateStock(int id, int stock) {
        String sql = "UPDATE t_drink SET stock = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, stock);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新库存失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    private Drink mapRow(ResultSet rs) throws SQLException {
        Drink d = new Drink();
        d.setId(rs.getInt("id"));
        d.setCategoryId(rs.getInt("category_id"));
        d.setName(rs.getString("name"));
        d.setPrice(rs.getDouble("price"));
        d.setImage(rs.getString("image"));
        d.setStock(rs.getInt("stock"));
        d.setDiscountRate(rs.getDouble("discount_rate"));
        d.setStatus(rs.getInt("status"));
        d.setCategoryName(rs.getString("category_name"));
        return d;
    }
}
