package com.example.action;

import com.example.dao.AdminLogDao;
import com.example.dao.CategoryDao;
import com.example.dao.DrinkDao;
import com.example.dao.GroupDealDao;
import com.example.entity.AdminLog;
import com.example.entity.Category;
import com.example.entity.Drink;
import com.example.entity.GroupDeal;
import com.example.entity.Member;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.List;
import java.util.Map;

/**
 * 菜单模块：顾客端浏览 + 管理端维护
 * 顾客端 action 挂根命名空间；管理端 action 挂 /admin 命名空间（见 struts.xml）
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

    private final DrinkDao drinkDao = new DrinkDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final AdminLogDao adminLogDao = new AdminLogDao();
    private final GroupDealDao groupDealDao = new GroupDealDao();

    /** 统一写管理员操作日志 */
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

    /** 顾客端：菜单列表（可按分类筛选） */
    public String list() {
        categories = categoryDao.findAll();
        drinks = (categoryId == null || categoryId <= 0)
                ? drinkDao.findOnSale()
                : drinkDao.findOnSaleByCategory(categoryId);
        groupDeals = groupDealDao.findAvailable();
        return SUCCESS;
    }

    /** 管理端：饮品管理列表（含下架饮品 + 分类列表） */
    public String adminList() {
        adminFill();
        return SUCCESS;
    }

    /** 管理端：新增饮品 */
    public String add() {
        if (drink.getName() == null || drink.getName().trim().isEmpty()
                || drink.getPrice() <= 0) {
            msg = "饮品名称和价格必须填写";
            adminFill();
            return ERROR;
        }
        drink.setName(drink.getName().trim());
        drinkDao.insert(drink);
        return SUCCESS;
    }

    /** 填充管理端列表数据 */
    private void adminFill() {
        categories = categoryDao.findAll();
        drinks = drinkDao.findAll();
    }

    /** 管理端：进入编辑页（回显） */
    public String toEdit() {
        Drink db = drinkDao.findById(id);
        if (db == null) {
            return ERROR;
        }
        // 回显到表单
        this.drink = db;
        this.categories = categoryDao.findAll();
        return SUCCESS;
    }

    /** 管理端：保存编辑 */
    public String update() {
        Drink db = drinkDao.findById(drink.getId());
        if (db == null) return ERROR;
        drinkDao.update(drink);
        adminLog("饮品", "编辑", drink.getName() + "(#" + drink.getId() + ")",
                db.getPrice() + " -> " + drink.getPrice() + " / 状态 " + db.getStatus() + "->" + drink.getStatus());
        return SUCCESS;
    }

    /** 管理端：上/下架切换 */
    public String toggleStatus() {
        Drink db = drinkDao.findById(id);
        if (db != null) {
            int ns = db.getStatus() == 1 ? 0 : 1;
            drinkDao.updateStatus(id, ns);
            adminLog("饮品", ns == 1 ? "上架" : "下架",
                    db.getName() + "(#" + id + ")",
                    ns == 1 ? "已上架" : "已下架");
        }
        return SUCCESS;
    }

    /** 管理端：新增分类 */
    public String addCategory() {
        if (categoryName == null || categoryName.trim().isEmpty()) return SUCCESS;
        if (categoryDao.findByName(categoryName.trim()) != null) return SUCCESS;
        Category c = new Category();
        c.setName(categoryName.trim());
        c.setSort(categoryDao.findAll().size() + 1);
        categoryDao.insert(c);
        adminLog("分类", "新增", categoryName.trim(), "新增分类");
        return SUCCESS;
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
