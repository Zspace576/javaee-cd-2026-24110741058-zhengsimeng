package com.example.action;

import com.example.entity.Drink;
import com.example.entity.Member;
import com.example.entity.Order;
import com.example.service.DrinkService;
import com.example.service.MemberService;
import com.example.service.OrderService;
import com.example.util.ClientIpUtil;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.ServletActionContext;

import java.util.List;

/**
 * 管理端：订单处理、库存管理、会员管理
 * 规则在对应 Service，本类只做参数绑定、调用与结果页选择
 */
public class AdminAction extends ActionSupport {

    private Integer id;
    private Integer stock;
    private String msg;
    private List<Order> orders;
    private List<Drink> drinks;
    private List<Member> members;

    private final OrderService orderService = new OrderService();
    private final DrinkService drinkService = new DrinkService();
    private final MemberService memberService = new MemberService();

    public String orders() {
        orders = orderService.listAll();
        return SUCCESS;
    }

    public String orderNext() {
        OrderService.StatusResult result = orderService.advanceStatus(id, operator(), clientIp());
        msg = result.getMessage();
        return SUCCESS;
    }

    public String stock() {
        drinks = drinkService.listAll();
        return SUCCESS;
    }

    public String stockUpdate() {
        drinkService.updateStock(id, stock, operator(), clientIp());
        return SUCCESS;
    }

    public String members() {
        members = memberService.listAll();
        return SUCCESS;
    }

    public String memberToggle() {
        memberService.toggleStatus(id, operator(), clientIp());
        return SUCCESS;
    }

    private Member operator() {
        return (Member) ActionContext.getContext().getSession().get("member");
    }

    private String clientIp() {
        return ClientIpUtil.getClientIp(ServletActionContext.getRequest());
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
