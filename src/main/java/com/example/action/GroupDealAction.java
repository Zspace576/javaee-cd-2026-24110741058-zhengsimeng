package com.example.action;

import com.example.dao.AdminLogDao;
import com.example.dao.DrinkDao;
import com.example.dao.GroupDealDao;
import com.example.entity.AdminLog;
import com.example.entity.Drink;
import com.example.entity.GroupDeal;
import com.example.entity.Member;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.List;
import java.util.Map;

/**
 * 团购活动管理（管理端）
 * 业务规则：团购价必须低于“原价合计”，且团购至少 2 杯；立省金额由服务端计算
 */
public class GroupDealAction extends ActionSupport {

    private GroupDeal deal = new GroupDeal();
    private List<GroupDeal> deals;
    private List<Drink> drinks;
    private String msg;

    private final GroupDealDao groupDealDao = new GroupDealDao();
    private final DrinkDao drinkDao = new DrinkDao();
    private final AdminLogDao adminLogDao = new AdminLogDao();

    /** 团购活动列表 + 新增表单 */
    public String adminList() {
        fill();
        return SUCCESS;
    }

    /** 新增团购活动 */
    public String add() {
        String error = validateForm();
        if (error != null) {
            msg = error;
            fill();
            return ERROR;
        }
        Drink d = drinkDao.findById(deal.getDrinkId());
        int qty = deal.getOriginalQty();
        double unit = d.getPrice() + ("L".equals(deal.getCupType()) ? 3 : 0);
        double originalTotal = unit * qty;
        deal.setName(deal.getName().trim());
        deal.setSaveAmount(Math.round((originalTotal - deal.getGroupPrice()) * 100) / 100.0);
        if (deal.getStock() == null || deal.getStock() < 0) {
            deal.setStock(100);
        }
        if (deal.getImage() == null || deal.getImage().trim().isEmpty()) {
            deal.setImage(d.getImage());
        }
        int id = groupDealDao.insert(deal);
        adminLog("团购", "新增", deal.getName() + "(#" + id + ")",
                "团购价 " + deal.getGroupPrice() + " 元 / 原价合计 " + originalTotal + " 元");
        return SUCCESS;
    }

    /** 校验新增参数，返回错误信息；通过返回 null */
    private String validateForm() {
        if (deal.getName() == null || deal.getName().trim().isEmpty()) {
            return "团购名称不能为空";
        }
        if (deal.getDrinkId() == null || drinkDao.findById(deal.getDrinkId()) == null) {
            return "请选择有效的饮品";
        }
        if (deal.getOriginalQty() == null || deal.getOriginalQty() < 2) {
            return "团购杯数至少为 2 杯";
        }
        Drink d = drinkDao.findById(deal.getDrinkId());
        double unit = d.getPrice() + ("L".equals(deal.getCupType()) ? 3 : 0);
        double originalTotal = unit * deal.getOriginalQty();
        if (deal.getGroupPrice() <= 0) {
            return "团购价必须大于 0";
        }
        if (deal.getGroupPrice() >= originalTotal) {
            return String.format("团购价必须低于原价合计 ¥%.2f，否则不构成优惠", originalTotal);
        }
        return null;
    }

    private void fill() {
        deals = groupDealDao.findAll();
        drinks = drinkDao.findAll();
    }

    private void adminLog(String module, String action, String target, String detail) {
        try {
            Map<String, Object> session = ActionContext.getContext().getSession();
            Member op = (Member) session.get("member");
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

    public GroupDeal getDeal() { return deal; }
    public void setDeal(GroupDeal deal) { this.deal = deal; }
    public List<GroupDeal> getDeals() { return deals; }
    public List<Drink> getDrinks() { return drinks; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
}
