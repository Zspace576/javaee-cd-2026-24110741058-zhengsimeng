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
            if (in == null) {
                throw new IllegalStateException("classpath 下未找到 jdbc.properties");
            }
            Properties prop = new Properties();
            prop.load(in);
            // 优先使用环境变量，便于部署时注入数据库账号密码，避免明文配置进入代码仓库
            driver   = env("MILKTEA_JDBC_DRIVER", prop.getProperty("jdbc.driver"));
            url      = env("MILKTEA_JDBC_URL", prop.getProperty("jdbc.url"));
            username = env("MILKTEA_JDBC_USERNAME", prop.getProperty("jdbc.username"));
            password = env("MILKTEA_JDBC_PASSWORD", prop.getProperty("jdbc.password"));
            Class.forName(driver);
        } catch (Exception e) {
            throw new RuntimeException("加载数据库配置失败", e);
        }
    }

    /** 读取环境变量，为空时回退到配置文件的值 */
    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.trim().isEmpty()) ? defaultValue : value.trim();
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
