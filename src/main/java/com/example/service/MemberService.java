package com.example.service;

import com.example.dao.MemberDao;
import com.example.entity.Member;
import com.example.util.PasswordUtil;

import java.util.List;

/**
 * 会员服务
 * 收拢：登录校验（密码比对、禁用判断、旧 MD5 登录后就地升级）、注册校验、积分余额刷新、启停用
 */
public class MemberService {

    private final MemberDao memberDao;
    private final AdminLogService adminLogService;

    public MemberService() {
        this(new MemberDao(), new AdminLogService());
    }

    public MemberService(MemberDao memberDao, AdminLogService adminLogService) {
        this.memberDao = memberDao;
        this.adminLogService = adminLogService;
    }

    /**
     * 登录
     *
     * @param ip 客户端 IP，管理员登录时写入操作日志
     */
    public LoginResult login(String phone, String password, String ip) {
        if (phone == null || phone.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return LoginResult.failure("请输入手机号和密码");
        }
        Member db = memberDao.findByPhone(phone.trim());
        if (db == null || !PasswordUtil.verify(password, db.getPassword())) {
            return LoginResult.failure("手机号或密码错误");
        }
        if (db.getStatus() == 0) {
            return LoginResult.failure("该账号已被禁用");
        }
        // 旧库无盐 MD5：登录成功后就地升级为 PBKDF2 加盐哈希
        // 若库结构尚未执行 sql/migrate_password_pbkdf2.sql（password 仍为 32 位），升级失败不影响本次登录
        if (PasswordUtil.isLegacy(db.getPassword())) {
            try {
                String upgraded = PasswordUtil.hash(password);
                memberDao.updatePassword(db.getId(), upgraded);
                db.setPassword(upgraded);
            } catch (RuntimeException ignored) {
                // 保留旧哈希，待运维执行迁移脚本后下次登录再升级
            }
        }
        boolean admin = "admin".equals(db.getRole());
        if (admin) {
            adminLogService.record(db, ip, "登录", "管理员登录",
                    db.getNickname() + "(" + db.getPhone() + ")", null);
        }
        return LoginResult.success(db, admin);
    }

    /** 注册：手机号格式、密码长度、手机号唯一 */
    public RegisterResult register(String phone, String password, String nickname) {
        if (phone == null || !phone.matches("^1\\d{10}$")) {
            return RegisterResult.failure("请输入正确的 11 位手机号");
        }
        if (password == null || password.length() < 6) {
            return RegisterResult.failure("密码至少 6 位");
        }
        if (memberDao.findByPhone(phone.trim()) != null) {
            return RegisterResult.failure("该手机号已注册");
        }
        Member m = new Member();
        m.setPhone(phone.trim());
        m.setPassword(PasswordUtil.hash(password));
        m.setNickname((nickname == null || nickname.trim().isEmpty())
                ? "用户" + phone.substring(7) : nickname.trim());
        memberDao.insert(m);
        return RegisterResult.success("注册成功，请登录");
    }

    /** 重新查库取最新会员信息（Session 中的积分可能是旧值） */
    public Member refresh(int memberId) {
        return memberDao.findById(memberId);
    }

    /** 管理端：会员列表 */
    public List<Member> listAll() {
        return memberDao.findAll();
    }

    /** 管理端：禁用/启用会员；管理员账号不允许被操作 */
    public void toggleStatus(Integer memberId, Member operator, String ip) {
        if (memberId == null) {
            return;
        }
        Member m = memberDao.findById(memberId);
        if (m == null || "admin".equals(m.getRole())) {
            return;
        }
        int newStatus = m.getStatus() == 1 ? 0 : 1;
        memberDao.updateStatus(memberId, newStatus);
        adminLogService.record(operator, ip, "会员",
                newStatus == 0 ? "禁用" : "启用",
                m.getNickname() + "(#" + memberId + ")",
                newStatus == 0 ? "已禁用" : "已启用");
    }

    /** 登录结果：成功时携带会员与是否管理员，失败时携带提示文案 */
    public static class LoginResult {
        private final Member member;
        private final boolean admin;
        private final String message;

        private LoginResult(Member member, boolean admin, String message) {
            this.member = member;
            this.admin = admin;
            this.message = message;
        }

        static LoginResult success(Member member, boolean admin) {
            return new LoginResult(member, admin, null);
        }

        static LoginResult failure(String message) {
            return new LoginResult(null, false, message);
        }

        public boolean isSuccess() { return member != null; }
        public Member getMember() { return member; }
        public boolean isAdmin() { return admin; }
        public String getMessage() { return message; }
    }

    /** 注册结果：成功时 message 为跳转提示，失败时为校验文案 */
    public static class RegisterResult {
        private final boolean success;
        private final String message;

        private RegisterResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        static RegisterResult success(String message) {
            return new RegisterResult(true, message);
        }

        static RegisterResult failure(String message) {
            return new RegisterResult(false, message);
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
    }
}
