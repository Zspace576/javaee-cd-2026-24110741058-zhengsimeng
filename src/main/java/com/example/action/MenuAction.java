package com.example.action;

import com.example.entity.Category;
import com.example.entity.Drink;
import com.example.entity.GroupDeal;
import com.example.entity.Member;
import com.example.service.CategoryService;
import com.example.service.DrinkService;
import com.example.service.GroupDealService;
import com.example.util.ClientIpUtil;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;
import org.apache.struts2.ServletActionContext;

import java.util.List;

/**
 * 菜单模块：顾客端浏览 + 管理端维护
 * 顾客端 action 挂根命名空间；管理端 action 挂 /admin 命名空间（见 struts.xml）
 * 上架状态、计价、增改与日志规则在 Service，本类只做参数绑定与结果页选择
 */
public class MenuAction extends ActionSupport {

    private Integer categoryId;          // 顾客端分类筛选
    private Integer id;                  // 编辑/上下架用主键
    private Drink drink = new Drink();   // 表单实体（新增/编辑）
    private String categoryName;         // 新增分类用
    private String msg;                  // 页面提示

    // 列表数据：JSP 通过 value stack 直接访问
    private List<Drink> drinks;
    private List<Category> categories;
    private List<GroupDeal> groupDeals;

    private final DrinkService drinkService = new DrinkService();
    private final CategoryService categoryService = new CategoryService();
    private final GroupDealService groupDealService = new GroupDealService();

    /** 顾客端：菜单列表（可按分类筛选） */
    public String list() {
        categories = categoryService.list();
        drinks = drinkService.listOnSale(categoryId);
        groupDeals = groupDealService.listAvailable();
        return SUCCESS;
    }

    /** 管理端：饮品管理列表（含下架饮品 + 分类列表） */
    public String adminList() {
        adminFill();
        return SUCCESS;
    }

    /** 管理端：新增饮品 */
    public String add() {
        String error = drinkService.add(drink);
        if (error != null) {
            msg = error;
            adminFill();
            return ERROR;
        }
        return SUCCESS;
    }

    /** 填充管理端列表数据 */
    private void adminFill() {
        categories = categoryService.list();
        drinks = drinkService.listAll();
    }

    /** 管理端：进入编辑页（回显） */
    public String toEdit() {
        Drink db = drinkService.find(id);
        if (db == null) {
            return ERROR;
        }
        this.drink = db;
        this.categories = categoryService.list();
        return SUCCESS;
    }

    /** 管理端：保存编辑 */
    public String update() {
        String error = drinkService.update(drink, operator(), clientIp());
        if (error != null) {
            msg = error;
            return ERROR;
        }
        return SUCCESS;
    }

    /** 管理端：上/下架切换 */
    public String toggleStatus() {
        drinkService.toggleStatus(id, operator(), clientIp());
        return SUCCESS;
    }

    /** 管理端：新增分类 */
    public String addCategory() {
        categoryService.add(categoryName, operator(), clientIp());
        return SUCCESS;
    }

    private Member operator() {
        return (Member) ActionContext.getContext().getSession().get("member");
    }

    private String clientIp() {
        return ClientIpUtil.getClientIp(ServletActionContext.getRequest());
    }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Drink getDrink() { return drink; }
    public void setDrink(Drink drink) { this.drink = drink; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }

    public List<Drink> getDrinks() { return drinks; }
    public List<Category> getCategories() { return categories; }
    public List<GroupDeal> getGroupDeals() { return groupDeals; }
}
