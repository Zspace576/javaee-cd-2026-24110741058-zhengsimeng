package com.example.dao;

import com.example.entity.Member;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 会员 DAO，对应表 t_member
 */
public class MemberDao {

    /** 按手机号查询会员（登录用） */
    public Member findByPhone(String phone) {
        String sql = "SELECT * FROM t_member WHERE phone = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, phone);
            rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("查询会员失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 按主键查询会员 */
    public Member findById(int id) {
        String sql = "SELECT * FROM t_member WHERE id = ?";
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
            throw new RuntimeException("查询会员失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 列出所有会员（管理端用） */
    public List<Member> findAll() {
        String sql = "SELECT * FROM t_member ORDER BY id";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            List<Member> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询会员列表失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 新增会员（注册），返回自增主键 */
    public int insert(Member m) {
        String sql = "INSERT INTO t_member(phone, password, nickname) VALUES(?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, m.getPhone());
            ps.setString(2, m.getPassword());
            ps.setString(3, m.getNickname());
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : -1;
        } catch (SQLException e) {
            throw new RuntimeException("注册会员失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /** 更新会员积分余额 */
    public void updatePoints(int id, int points) {
        String sql = "UPDATE t_member SET points = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, points);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新积分失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /** 更新密码哈希（注册写入、旧 MD5 登录后平滑升级） */
    public void updatePassword(int id, String passwordHash) {
        String sql = "UPDATE t_member SET password = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新密码失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /** 更新会员禁用状态（管理端用）：1 正常 / 0 禁用 */
    public void updateStatus(int id, int status) {
        String sql = "UPDATE t_member SET status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新状态失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /** 结果集 -> 实体 */
    private Member mapRow(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setId(rs.getInt("id"));
        m.setPhone(rs.getString("phone"));
        m.setPassword(rs.getString("password"));
        m.setNickname(rs.getString("nickname"));
        m.setPoints(rs.getInt("points"));
        m.setRole(rs.getString("role"));
        m.setStatus(rs.getInt("status"));
        m.setCreateTime(String.valueOf(rs.getTimestamp("create_time")));
        return m;
    }
}
