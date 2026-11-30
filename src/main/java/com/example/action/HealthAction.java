package com.example.action;

import com.example.util.DBUtil;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.ServletActionContext;

import javax.servlet.http.HttpServletResponse;
import java.sql.Connection;
import java.time.LocalDateTime;

/**
 * 健康检查：GET /health
 * 返回应用与数据库连接状态，供部署验证脚本使用。
 */
public class HealthAction extends ActionSupport {

    @Override
    public String execute() throws Exception {
        boolean dbOk = false;
        String error = "";
        try (Connection conn = DBUtil.getConnection()) {
            dbOk = conn.isValid(2);
        } catch (Exception e) {
            error = e.getClass().getSimpleName();
        }

        HttpServletResponse resp = ServletActionContext.getResponse();
        resp.setContentType("application/json;charset=UTF-8");
        resp.setStatus(dbOk ? HttpServletResponse.SC_OK : HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        resp.getWriter().write("{\"status\":\"" + (dbOk ? "UP" : "DOWN") + "\","
                + "\"app\":\"milktea-shop\","
                + "\"db\":" + dbOk + ","
                + "\"error\":\"" + error + "\","
                + "\"time\":\"" + LocalDateTime.now() + "\"}");
        return null;
    }
}
