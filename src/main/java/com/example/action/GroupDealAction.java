package com.example.action;

import com.example.entity.Drink;
import com.example.entity.GroupDeal;
import com.example.entity.Member;
import com.example.service.DrinkService;
import com.example.service.GroupDealService;
import com.example.util.ClientIpUtil;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.ServletActionContext;

import java.util.List;

/**
 * 团购活动管理（管理端）
 * 业务规则（至少 2 杯、团购价必须低于原价合计、立省金额计算）在 GroupDealService
 */
public class GroupDealAction extends ActionSupport {

    private GroupDeal deal = new GroupDeal();
    private List<GroupDeal> deals;
    private List<Drink> drinks;
    private String msg;

    private final GroupDealService groupDealService = new GroupDealService();
    private final DrinkService drinkService = new DrinkService();

    /** 团购活动列表 + 新增表单 */
    public String adminList() {
        fill();
        return SUCCESS;
    }

    /** 新增团购活动 */
    public String add() {
        String error = groupDealService.add(deal, operator(), clientIp());
        if (error != null) {
            msg = error;
            fill();
            return ERROR;
        }
        return SUCCESS;
    }

    private void fill() {
        deals = groupDealService.listAll();
        drinks = drinkService.listAll();
    }

    private Member operator() {
        return (Member) ActionContext.getContext().getSession().get("member");
    }

    private String clientIp() {
        return ClientIpUtil.getClientIp(ServletActionContext.getRequest());
    }

    public GroupDeal getDeal() { return deal; }
    public void setDeal(GroupDeal deal) { this.deal = deal; }
    public List<GroupDeal> getDeals() { return deals; }
    public List<Drink> getDrinks() { return drinks; }
    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
}
