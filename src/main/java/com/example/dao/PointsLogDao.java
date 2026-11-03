package com.example.dao;

import com.example.entity.PointsLog;
import com.example.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 积分流水 DAO，对应表 t_points_log
 */
public class PointsLogDao {

    /** 查询会员的积分流水（按时间倒序） */
    public List<PointsLog> findByMember(int memberId) {
        String sql = "SELECT * FROM t_points_log WHERE member_id = ? ORDER BY id DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, memberId);
            rs = ps.executeQuery();
            List<PointsLog> list = new ArrayList<>();
            while (rs.next()) {
                PointsLog log = new PointsLog();
                log.setId(rs.getInt("id"));
                log.setMemberId(rs.getInt("member_id"));
                int orderId = rs.getInt("order_id");
                log.setOrderId(rs.wasNull() ? null : orderId);
                log.setChange(rs.getInt("change"));
                log.setBalance(rs.getInt("balance"));
                log.setRemark(rs.getString("remark"));
                log.setCreateTime(String.valueOf(rs.getTimestamp("create_time")));
                list.add(log);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询积分流水失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }
}
