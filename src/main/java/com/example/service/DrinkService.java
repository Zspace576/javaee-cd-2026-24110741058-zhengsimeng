package com.example.service;

import com.example.dao.DrinkDao;
import com.example.entity.Drink;
import com.example.entity.Member;

import java.util.List;

/**
 * 饮品服务
 * 收拢：上架状态筛选、杯型加价（大杯 +3 元）计价、管理端增改/上下架/库存调整与日志
 */
public class DrinkService {

    /** 大杯在单价基础上加价（元） */
    private static final double LARGE_CUP_EXTRA = 3;

    private final DrinkDao drinkDao;
    private final AdminLogService adminLogService;

    public DrinkService() {
        this(new DrinkDao(), new AdminLogService());
    }

    public DrinkService(DrinkDao drinkDao, AdminLogService adminLogService) {
        this.drinkDao = drinkDao;
        this.adminLogService = adminLogService;
    }

    /** 顾客端：上架饮品，categoryId 为空或非正数时返回全部上架饮品 */
    public List<Drink> listOnSale(Integer categoryId) {
        return (categoryId == null || categoryId <= 0)
                ? drinkDao.findOnSale()
                : drinkDao.findOnSaleByCategory(categoryId);
    }

    /** 管理端：全部饮品（含下架） */
    public List<Drink> listAll() {
        return drinkDao.findAll();
    }

    /** 按主键查询饮品，id 为空返回 null */
    public Drink find(Integer id) {
        return id == null ? null : drinkDao.findById(id);
    }

    /** 杯型计价：L 大杯加价，其余按原价 */
    public double unitPrice(double price, String cup) {
        return "L".equals(cup) ? price + LARGE_CUP_EXTRA : price;
    }

    /** 饮品在指定杯型下的单价 */
    public double unitPrice(Drink drink, String cup) {
        return unitPrice(drink.getPrice(), cup);
    }

    /**
     * 管理端：新增饮品
     *
     * @return 校验失败返回提示文案，成功返回 null
     */
    public String add(Drink drink) {
        if (drink.getName() == null || drink.getName().trim().isEmpty()
                || drink.getPrice() <= 0) {
            return "饮品名称和价格必须填写";
        }
        drink.setName(drink.getName().trim());
        drinkDao.insert(drink);
        return null;
    }

    /**
     * 管理端：保存编辑（价格、库存、分类、名称），并记录变更日志
     *
     * @return 饮品不存在时返回提示文案，成功返回 null
     */
    public String update(Drink drink, Member operator, String ip) {
        Drink db = find(drink.getId());
        if (db == null) {
            return "饮品不存在";
        }
        drinkDao.update(drink);
        adminLogService.record(operator, ip, "饮品", "编辑",
                drink.getName() + "(#" + drink.getId() + ")",
                db.getPrice() + " -> " + drink.getPrice() + " / 状态 " + db.getStatus() + "->" + drink.getStatus());
        return null;
    }

    /** 管理端：上/下架切换 */
    public void toggleStatus(Integer id, Member operator, String ip) {
        Drink db = find(id);
        if (db == null) {
            return;
        }
        int newStatus = db.getStatus() == 1 ? 0 : 1;
        drinkDao.updateStatus(id, newStatus);
        adminLogService.record(operator, ip, "饮品", newStatus == 1 ? "上架" : "下架",
                db.getName() + "(#" + id + ")",
                newStatus == 1 ? "已上架" : "已下架");
    }

    /** 管理端：补货/修改库存，非法值（空或负数）不落库 */
    public void updateStock(Integer id, Integer stock, Member operator, String ip) {
        Drink db = find(id);
        if (db == null || stock == null || stock < 0) {
            return;
        }
        int before = db.getStock();
        drinkDao.updateStock(id, stock);
        adminLogService.record(operator, ip, "库存", "补货",
                db.getName() + "(#" + id + ")", before + "->" + stock);
    }
}
