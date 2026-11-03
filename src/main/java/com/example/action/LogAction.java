package com.example.action;

import com.example.dao.AdminLogDao;
import com.example.entity.AdminLog;
import com.opensymphony.xwork2.ActionSupport;

import java.util.List;

/**
 * 管理员操作日志查看（按模块过滤）
 */
public class LogAction extends ActionSupport {

    private String module;      // URL 参数：模块过滤
    private List<AdminLog> logs;

    private final AdminLogDao adminLogDao = new AdminLogDao();

    public String view() {
        logs = adminLogDao.findByModule(module);
        return SUCCESS;
    }

    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
    public List<AdminLog> getLogs() { return logs; }
}
