package com.example.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * JDBC 数据库连接工具类
 * 从 jdbc.properties 读取配置，统一管理连接的获取与释放
 */
public class DBUtil {

    private static String driver;
    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream in = DBUtil.class.getClassLoader()
                .getResourceAsStream("jdbc.properties")) {
            Properties prop = new Properties();
            prop.load(in);
            driver   = prop.getProperty("jdbc.driver");
            url      = prop.getProperty("jdbc.url");
            username = prop.getProperty("jdbc.username");
            password = prop.getProperty("jdbc.password");
            Class.forName(driver);
        } catch (Exception e) {
            throw new RuntimeException("加载数据库配置失败", e);
        }
    }

    /** 获取数据库连接 */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /** 统一释放资源（结果集 + 语句 + 连接） */
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        try { if (rs != null)   rs.close(); }   catch (SQLException ignored) { }
        try { if (stmt != null) stmt.close(); } catch (SQLException ignored) { }
        try { if (conn != null) conn.close(); } catch (SQLException ignored) { }
    }

    /** 统一释放资源（语句 + 连接） */
    public static void close(Connection conn, Statement stmt) {
        close(conn, stmt, null);
    }
}
