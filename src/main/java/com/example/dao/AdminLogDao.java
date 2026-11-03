package com.example.dao;

import com.example.entity.AdminLog;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理员操作日志 DAO
 */
public class AdminLogDao {

    /** 插入一条操作日志 */
    public void insert(AdminLog log) {
        String sql = "INSERT INTO t_admin_log(member_id, operator, module, action, target, detail, ip) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, log.getMemberId());
            ps.setString(2, log.getOperator());
            ps.setString(3, log.getModule());
            ps.setString(4, log.getAction());
            ps.setString(5, log.getTarget());
            ps.setString(6, log.getDetail());
            ps.setString(7, log.getIp());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("写操作日志失败", e);
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /** 查询全部日志（按时间倒序） */
    public List<AdminLog> findAll() {
        return query("SELECT * FROM t_admin_log ORDER BY id DESC", null);
    }

    /** 按模块过滤（module 为空则返回全部） */
    public List<AdminLog> findByModule(String module) {
        if (module == null || module.trim().isEmpty()) {
            return findAll();
        }
        return query("SELECT * FROM t_admin_log WHERE module = ? ORDER BY id DESC", module);
    }

    private List<AdminLog> query(String sql, String module) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            if (module != null) ps.setString(1, module);
            rs = ps.executeQuery();
            List<AdminLog> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询操作日志失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    private AdminLog mapRow(ResultSet rs) throws SQLException {
        AdminLog log = new AdminLog();
        log.setId(rs.getInt("id"));
        log.setMemberId(rs.getInt("member_id"));
        log.setOperator(rs.getString("operator"));
        log.setModule(rs.getString("module"));
        log.setAction(rs.getString("action"));
        log.setTarget(rs.getString("target"));
        log.setDetail(rs.getString("detail"));
        log.setIp(rs.getString("ip"));
        log.setCreateTime(String.valueOf(rs.getTimestamp("create_time")));
        return log;
    }
}
