package com.example.dao;

import com.example.entity.Category;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 饮品分类 DAO，对应表 t_category
 */
public class CategoryDao {

    /** 查询全部分类（按 sort 排序） */
    public List<Category> findAll() {
        String sql = "SELECT * FROM t_category ORDER BY sort";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            List<Category> list = new ArrayList<>();
            while (rs.next()) {
                Category c = new Category();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setSort(rs.getInt("sort"));
                list.add(c);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询分类失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 按名称查询（判断分类是否重复） */
    public Category findByName(String name) {
        String sql = "SELECT * FROM t_category WHERE name = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, name);
            rs = ps.executeQuery();
            if (!rs.next()) {
                return null;
            }
            Category c = new Category();
            c.setId(rs.getInt("id"));
            c.setName(rs.getString("name"));
            c.setSort(rs.getInt("sort"));
            return c;
        } catch (SQLException e) {
            throw new RuntimeException("查询分类失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 新增分类 */
    public int insert(Category c) {
        String sql = "INSERT INTO t_category(name, sort) VALUES(?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, c.getName());
            ps.setInt(2, c.getSort() == null ? 0 : c.getSort());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        } catch (SQLException e) {
            throw new RuntimeException("新增分类失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }
}
