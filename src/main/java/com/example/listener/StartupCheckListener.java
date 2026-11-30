package com.example.listener;

import com.example.util.DBUtil;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.Connection;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 启动自检：应用启动时检查数据库连接，把结果写入容器日志。
 * 不阻断启动，便于在数据库暂时不可用时仍能通过 /health 观察状态。
 */
@WebListener
public class StartupCheckListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(StartupCheckListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (Connection conn = DBUtil.getConnection()) {
            if (conn.isValid(2)) {
                LOG.info("启动自检：数据库连接正常");
            } else {
                LOG.warning("启动自检：数据库连接无效");
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "启动自检：数据库连接失败，请检查 MILKTEA_JDBC_* 配置", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) { }
}
