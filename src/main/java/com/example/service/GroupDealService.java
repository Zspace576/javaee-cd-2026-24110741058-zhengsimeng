package com.example.service;

import com.example.dao.GroupDealDao;
import com.example.entity.Drink;
import com.example.entity.GroupDeal;
import com.example.entity.Member;

import java.util.List;

/**
 * 团购活动服务
 * 收拢：可售团购列表、管理端新增校验（至少 2 杯、团购价必须低于原价合计）、立省金额计算与日志
 */
public class GroupDealService {

    /** 默认券库存（新增时未填或为负时使用） */
    private static final int DEFAULT_STOCK = 100;
    /** 团购最少杯数 */
    private static final int MIN_CUPS = 2;

    private final GroupDealDao groupDealDao;
    private final DrinkService drinkService;
    private final AdminLogService adminLogService;

    public GroupDealService() {
        this(new GroupDealDao(), new DrinkService(), new AdminLogService());
    }

    public GroupDealService(GroupDealDao groupDealDao, DrinkService drinkService,
                            AdminLogService adminLogService) {
        this.groupDealDao = groupDealDao;
        this.drinkService = drinkService;
        this.adminLogService = adminLogService;
    }

    /** 顾客端：全部上架团购 */
    public List<GroupDeal> listAvailable() {
        return groupDealDao.findAvailable();
    }

    /** 管理端：全部团购 */
    public List<GroupDeal> listAll() {
        return groupDealDao.findAll();
    }

    /** 按主键查询团购，id 为空返回 null */
    public GroupDeal find(Integer id) {
        return id == null ? null : groupDealDao.findById(id);
    }

    /**
     * 管理端：新增团购活动
     * 立省金额 = 原价合计（单价 × 杯数，大杯含加价）- 团购价
     *
     * @return 校验失败返回提示文案，成功返回 null
     */
    public String add(GroupDeal deal, Member operator, String ip) {
        String error = validate(deal);
        if (error != null) {
            return error;
        }
        Drink drink = drinkService.find(deal.getDrinkId());
        double originalTotal = drinkService.unitPrice(drink, deal.getCupType()) * deal.getOriginalQty();
        deal.setName(deal.getName().trim());
        deal.setSaveAmount(Math.round((originalTotal - deal.getGroupPrice()) * 100) / 100.0);
        if (deal.getStock() == null || deal.getStock() < 0) {
            deal.setStock(DEFAULT_STOCK);
        }
        if (deal.getImage() == null || deal.getImage().trim().isEmpty()) {
            deal.setImage(drink.getImage());
        }
        int id = groupDealDao.insert(deal);
        adminLogService.record(operator, ip, "团购", "新增",
                deal.getName() + "(#" + id + ")",
                "团购价 " + deal.getGroupPrice() + " 元 / 原价合计 " + originalTotal + " 元");
        return null;
    }

    /** 校验新增参数，返回错误信息；通过返回 null */
    private String validate(GroupDeal deal) {
        if (deal.getName() == null || deal.getName().trim().isEmpty()) {
            return "团购名称不能为空";
        }
        if (deal.getDrinkId() == null || drinkService.find(deal.getDrinkId()) == null) {
            return "请选择有效的饮品";
        }
        if (deal.getOriginalQty() == null || deal.getOriginalQty() < MIN_CUPS) {
            return "团购杯数至少为 " + MIN_CUPS + " 杯";
        }
        Drink drink = drinkService.find(deal.getDrinkId());
        double originalTotal = drinkService.unitPrice(drink, deal.getCupType()) * deal.getOriginalQty();
        if (deal.getGroupPrice() <= 0) {
            return "团购价必须大于 0";
        }
        if (deal.getGroupPrice() >= originalTotal) {
            return String.format("团购价必须低于原价合计 ¥%.2f，否则不构成优惠", originalTotal);
        }
        return null;
    }
}
