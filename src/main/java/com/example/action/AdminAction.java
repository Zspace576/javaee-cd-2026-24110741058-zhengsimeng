package com.example.action;

import com.example.dao.AdminLogDao;
import com.example.dao.DrinkDao;
import com.example.dao.MemberDao;
import com.example.dao.OrderDao;
import com.example.entity.AdminLog;
import com.example.entity.Drink;
import com.example.entity.Member;
import com.example.entity.Order;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.List;
import java.util.Map;

public class AdminAction extends ActionSupport {

    private Integer id;
    private Integer stock;
    private String msg;
    private List<Order> orders;
    private List<Drink> drinks;
    private List<Member> members;

    private final OrderDao orderDao = new OrderDao();
    private final DrinkDao drinkDao = new DrinkDao();
    private final MemberDao memberDao = new MemberDao();
    private final AdminLogDao adminLogDao = new AdminLogDao();

    public String orders() { orders = orderDao.findAll(); return SUCCESS; }

    public String orderNext() {
        Order o = orderDao.findById(id);
        if (o == null) {
            msg = "订单不存在";
            return SUCCESS;
        }
        String before = o.getStatus();
        String after = "PAID".equals(before) ? "MAKING" : "MAKING".equals(before) ? "DONE" : before;
        if (after.equals(before)) {
            msg = "订单已完成，不能再次流转";
            return SUCCESS;
        }
        // 带“当前状态”条件更新：并发下只有第一个操作生效，避免状态跳变
        int rows = orderDao.updateStatus(id, before, after);
        if (rows == 1) {
            log("订单", "状态流转", "#" + id, before + "->" + after);
        } else {
            msg = "订单状态已被其他管理员修改，请刷新后重试";
        }
        return SUCCESS;
    }

    public String stock() { drinks = drinkDao.findAll(); return SUCCESS; }

    public String stockUpdate() {
        Drink d = drinkDao.findById(id);
        if (d != null && stock != null && stock >= 0) {
            int before = d.getStock();
            drinkDao.updateStock(id, stock);
            log("库存", "补货", d.getName() + "(#" + id + ")", before + "->" + stock);
        }
        return SUCCESS;
    }

    public String members() { members = memberDao.findAll(); return SUCCESS; }

    public String memberToggle() {
        Member m = memberDao.findById(id);
        if (m != null && !"admin".equals(m.getRole())) {
            int ns = m.getStatus() == 1 ? 0 : 1;
            memberDao.updateStatus(id, ns);
            log("会员", ns == 0 ? "禁用" : "启用", m.getNickname() + "(#" + id + ")", ns == 0 ? "已禁用" : "已启用");
        }
        return SUCCESS;
    }

    private void log(String module, String action, String target, String detail) {
        try {
            Member op = (Member) ActionContext.getContext().getSession().get("member");
            if (op == null) return;
            AdminLog l = new AdminLog();
            l.setMemberId(op.getId());
            l.setOperator(op.getNickname());
            l.setModule(module);
            l.setAction(action);
            l.setTarget(target);
            l.setDetail(detail);
            l.setIp("127.0.0.1");
            adminLogDao.insert(l);
        } catch (Exception ignored) { }
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
    public List<Order> getOrders() { return orders; }
    public List<Drink> getDrinks() { return drinks; }
    public List<Member> getMembers() { return members; }
}
