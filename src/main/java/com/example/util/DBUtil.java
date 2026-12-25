package com.example.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * JDBC 数据库连接工具类
 * 配置来源优先级：环境变量 > .env 文件 > classpath:jdbc.properties（可选，不入库）
 * .env 查找位置：${catalina.base}/.env（Tomcat 部署）与 ${user.dir}/.env（本地运行）
 * 参考 .env.example；仓库中不保存任何真实密码
 */
public class DBUtil {

    private static String driver;
    private static String url;
    private static String username;
    private static String password;

    static {
        try {
            Properties prop = new Properties();
            try (InputStream in = DBUtil.class.getClassLoader()
                    .getResourceAsStream("jdbc.properties")) {
                if (in != null) {
                    prop.load(in);
                }
            }
            Map<String, String> dotEnv = loadDotEnv();
            driver = resolve("MILKTEA_JDBC_DRIVER", dotEnv, prop.getProperty("jdbc.driver"),
                    "com.mysql.cj.jdbc.Driver");
            url = resolve("MILKTEA_JDBC_URL", dotEnv, prop.getProperty("jdbc.url"), null);
            username = resolve("MILKTEA_JDBC_USERNAME", dotEnv, prop.getProperty("jdbc.username"), null);
            password = resolve("MILKTEA_JDBC_PASSWORD", dotEnv, prop.getProperty("jdbc.password"), "");
            if (url == null || username == null) {
                throw new IllegalStateException("数据库连接未配置：请设置环境变量 MILKTEA_JDBC_URL / "
                        + "MILKTEA_JDBC_USERNAME / MILKTEA_JDBC_PASSWORD，"
                        + "或在 CATALINA_BASE/.env 中提供同名配置（参考 .env.example）");
            }
            Class.forName(driver);
        } catch (Exception e) {
            throw new RuntimeException("加载数据库配置失败", e);
        }
    }

    /** 读取 .env：KEY=VALUE，支持 # 注释与成对引号，不覆盖已存在的键 */
    private static Map<String, String> loadDotEnv() {
        Map<String, String> values = new HashMap<>();
        String[] dirs = {System.getProperty("catalina.base"), System.getProperty("user.dir")};
        for (String dir : dirs) {
            if (dir == null) {
                continue;
            }
            File file = new File(dir, ".env");
            if (!file.isFile()) {
                continue;
            }
            try {
                List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
                for (String line : lines) {
                    String text = line.trim();
                    if (text.isEmpty() || text.startsWith("#")) {
                        continue;
                    }
                    int idx = text.indexOf('=');
                    if (idx <= 0) {
                        continue;
                    }
                    String key = text.substring(0, idx).trim();
                    String value = text.substring(idx + 1).trim();
                    if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                            || (value.startsWith("'") && value.endsWith("'")))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    if (!values.containsKey(key)) {
                        values.put(key, value);
                    }
                }
            } catch (IOException ignored) {
                // .env 不可读时忽略，继续尝试其他配置来源
            }
        }
        return values;
    }

    /** 环境变量 -> .env -> 配置文件 -> 默认值 */
    private static String resolve(String key, Map<String, String> dotEnv,
                                  String propValue, String defaultValue) {
        String env = System.getenv(key);
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        String fileValue = dotEnv.get(key);
        if (fileValue != null && !fileValue.trim().isEmpty()) {
            return fileValue.trim();
        }
        if (propValue != null && !propValue.trim().isEmpty()) {
            return propValue.trim();
        }
        return defaultValue;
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
