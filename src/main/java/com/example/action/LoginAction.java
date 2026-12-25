package com.example.action;

import com.example.entity.Member;
import com.example.service.MemberService;
import com.example.util.ClientIpUtil;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.ServletActionContext;

/**
 * 登录 / 注册 / 退出
 * 只负责参数绑定、调用 Service 与选择结果页
 */
public class LoginAction extends ActionSupport {

    private String phone;
    private String password;
    private String nickname;
    private String msg;

    private final MemberService memberService = new MemberService();

    /** 登录 */
    public String login() {
        MemberService.LoginResult result = memberService.login(phone, password, clientIp());
        if (!result.isSuccess()) {
            msg = result.getMessage();
            return ERROR;
        }
        // 登录成功：会员信息放入 Session
        ActionContext.getContext().getSession().put("member", result.getMember());
        // 管理员进管理端首页，会员回首页
        return result.isAdmin() ? "adminIndex" : SUCCESS;
    }

    /** 注册 */
    public String register() {
        MemberService.RegisterResult result = memberService.register(phone, password, nickname);
        msg = result.getMessage();
        return result.isSuccess() ? "toLogin" : INPUT;
    }

    /** 退出登录 */
    public String logout() {
        ActionContext.getContext().getSession().clear();
        return SUCCESS;
    }

    private String clientIp() {
        return ClientIpUtil.getClientIp(ServletActionContext.getRequest());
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
