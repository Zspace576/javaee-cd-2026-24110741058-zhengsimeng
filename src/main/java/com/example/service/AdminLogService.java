package com.example.service;

import com.example.dao.AdminLogDao;
import com.example.entity.AdminLog;
import com.example.entity.Member;

import java.util.List;

/**
 * 管理员操作日志服务
 * 统一日志写入结构：操作人、IP 由调用方（Action）提供，写日志失败不影响主流程
 */
public class AdminLogService {

    private final AdminLogDao adminLogDao;

    public AdminLogService() {
        this(new AdminLogDao());
    }

    public AdminLogService(AdminLogDao adminLogDao) {
        this.adminLogDao = adminLogDao;
    }

    /** 记录一条操作日志；operator 为空或写库异常时静默跳过 */
    public void record(Member operator, String ip,
                       String module, String action, String target, String detail) {
        if (operator == null) {
            return;
        }
        AdminLog log = new AdminLog();
        log.setMemberId(operator.getId());
        log.setOperator(operator.getNickname());
        log.setModule(module);
        log.setAction(action);
        log.setTarget(target);
        log.setDetail(detail);
        log.setIp(ip);
        try {
            adminLogDao.insert(log);
        } catch (Exception ignored) {
            // 日志失败不阻断业务
        }
    }

    /** 查询操作日志，module 为空返回全部 */
    public List<AdminLog> list(String module) {
        return adminLogDao.findByModule(module);
    }
}
