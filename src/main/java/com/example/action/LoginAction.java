package com.example.action;

import com.example.dao.AdminLogDao;
import com.example.dao.MemberDao;
import com.example.entity.AdminLog;
import com.example.entity.Member;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.Map;

/**
 * 登录 / 注册 / 退出
 */
public class LoginAction extends ActionSupport {

    private String phone;
    private String password;
    private String nickname;
    private String msg;

    private final MemberDao memberDao = new MemberDao();
    private final AdminLogDao adminLogDao = new AdminLogDao();

    /** 登录 */
    public String login() {
        if (phone == null || phone.trim().isEmpty()
                || password == null || password.isEmpty()) {
            msg = "请输入手机号和密码";
            return ERROR;
        }
        Member db = memberDao.findByPhone(phone.trim());
        if (db == null || !db.getPassword().equals(MemberDao.md5(password))) {
            msg = "手机号或密码错误";
            return ERROR;
        }
        if (db.getStatus() == 0) {
            msg = "该账号已被禁用";
            return ERROR;
        }
        // 登录成功：会员信息放入 Session
        Map<String, Object> session = ActionContext.getContext().getSession();
        session.put("member", db);
        // 管理员登录写日志
        if ("admin".equals(db.getRole())) {
            AdminLog l = new AdminLog();
            l.setMemberId(db.getId());
            l.setOperator(db.getNickname());
            l.setModule("登录");
            l.setAction("管理员登录");
            l.setTarget(db.getNickname() + "(" + db.getPhone() + ")");
            l.setIp("127.0.0.1");
            try { adminLogDao.insert(l); } catch (Exception ignored) { }
        }
        // 管理员进管理端首页，会员回首页
        return "admin".equals(db.getRole()) ? "adminIndex" : SUCCESS;
    }

    /** 注册 */
    public String register() {
        if (phone == null || !phone.matches("^1\\d{10}$")) {
            msg = "请输入正确的 11 位手机号";
            return INPUT;
        }
        if (password == null || password.length() < 6) {
            msg = "密码至少 6 位";
            return INPUT;
        }
        if (memberDao.findByPhone(phone.trim()) != null) {
            msg = "该手机号已注册";
            return INPUT;
        }
        Member m = new Member();
        m.setPhone(phone.trim());
        m.setPassword(MemberDao.md5(password));
        m.setNickname((nickname == null || nickname.trim().isEmpty())
                ? "用户" + phone.substring(7) : nickname.trim());
        memberDao.insert(m);
        msg = "注册成功，请登录";
        return "toLogin";
    }

    /** 退出登录 */
    public String logout() {
        ActionContext.getContext().getSession().clear();
        return SUCCESS;
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
}
