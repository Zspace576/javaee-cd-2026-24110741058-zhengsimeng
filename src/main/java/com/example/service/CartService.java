package com.example.service;

import com.example.entity.Drink;
import com.example.entity.GroupDeal;
import com.example.entity.OrderItem;

import java.util.List;

/**
 * 购物车服务
 * 购物车实体仍保存在 Session，本服务只处理业务规则：
 * 饮品/团购券库存校验、团购券数 × 杯数换算、金额合计、移除与清空
 */
public class CartService {

    private final DrinkService drinkService;
    private final GroupDealService groupDealService;

    public CartService() {
        this(new DrinkService(), new GroupDealService());
    }

    public CartService(DrinkService drinkService, GroupDealService groupDealService) {
        this.drinkService = drinkService;
        this.groupDealService = groupDealService;
    }

    /** 选规格页：校验饮品上架；带 dealId 时校验团购有效（存在、上架、属于该饮品、券库存 > 0） */
    public DetailView loadDetail(Integer drinkId, Integer dealId) {
        Drink drink = drinkService.find(drinkId);
        if (drink == null || drink.getStatus() == 0) {
            return DetailView.error("饮品不存在或已下架");
        }
        GroupDeal deal = null;
        if (dealId != null) {
            deal = groupDealService.find(dealId);
            if (deal == null || deal.getStatus() == 0
                    || !deal.getDrinkId().equals(drink.getId()) || deal.getStock() <= 0) {
                return DetailView.error("团购活动不存在或已结束");
            }
        }
        return DetailView.success(drink, deal);
    }

    /**
     * 加入购物车
     * 普通点单按杯计价（大杯 +3 元）；团购项按券计价，quantity 存“杯数”（券数 × 每券杯数）
     */
    public CartResult addItem(List<OrderItem> cart, Integer drinkId, Integer dealId,
                              String cup, String sweet, String ice, Integer quantity) {
        Drink drink = drinkService.find(drinkId);
        if (drink == null || drink.getStatus() == 0) {
            return CartResult.error("饮品不存在或已下架");
        }
        OrderItem item;
        if (dealId == null) {
            item = normalItem(drink, cup, sweet, ice, quantity);
        } else {
            GroupDeal deal = groupDealService.find(dealId);
            if (deal == null || deal.getStatus() == 0 || !deal.getDrinkId().equals(drink.getId())) {
                return CartResult.error("团购活动不存在或已下架");
            }
            if (deal.getStock() <= 0) {
                return CartResult.error("团购券已售罄");
            }
            int coupons = (quantity == null || quantity < 1) ? 1 : quantity;
            if (coupons > deal.getStock()) {
                return CartResult.error("团购券库存不足，仅剩 " + deal.getStock() + " 份");
            }
            item = dealItem(drink, deal, coupons);
        }
        cart.add(item);
        return CartResult.success();
    }

    /** 普通点单项 */
    private OrderItem normalItem(Drink drink, String cup, String sweet, String ice, Integer quantity) {
        int qty = (quantity == null || quantity < 1) ? 1 : quantity;
        double unit = drinkService.unitPrice(drink, cup);
        OrderItem item = new OrderItem();
        item.setDrinkId(drink.getId());
        item.setSpec(String.format("%s杯 / %s / %s",
                "L".equals(cup) ? "大" : "中", defaultOf(sweet, "正常糖"), defaultOf(ice, "正常冰")));
        item.setQuantity(qty);
        item.setSubtotal(unit * qty);
        item.setDrinkName(drink.getName());
        return item;
    }

    /** 团购项：一张券 = originalQty 杯，按券计价，quantity 存杯数 */
    private OrderItem dealItem(Drink drink, GroupDeal deal, int coupons) {
        OrderItem item = new OrderItem();
        item.setDrinkId(drink.getId());
        item.setDealId(deal.getId());
        item.setSpec(String.format("团购·%s（%s杯 × %d杯）",
                deal.getName(), "L".equals(deal.getCupType()) ? "大" : "中", deal.getOriginalQty()));
        item.setQuantity(deal.getOriginalQty() * coupons);
        item.setSubtotal(deal.getGroupPrice() * coupons);
        item.setDrinkName(drink.getName());
        return item;
    }

    /** 购物车金额合计 */
    public double total(List<OrderItem> cart) {
        double total = 0;
        if (cart == null) {
            return total;
        }
        for (OrderItem item : cart) {
            total += item.getSubtotal();
        }
        return total;
    }

    /** 按索引移除购物车项，索引越界忽略 */
    public void removeAt(List<OrderItem> cart, Integer index) {
        if (cart == null || index == null || index < 0 || index >= cart.size()) {
            return;
        }
        cart.remove(index.intValue());
    }

    /** 清空购物车 */
    public void clear(List<OrderItem> cart) {
        if (cart != null) {
            cart.clear();
        }
    }

    private String defaultOf(String value, String def) {
        return (value == null || value.trim().isEmpty()) ? def : value;
    }

    /** 选规格页结果：成功携带饮品与可选团购，失败携带提示文案 */
    public static class DetailView {
        private final Drink drink;
        private final GroupDeal deal;
        private final String message;

        private DetailView(Drink drink, GroupDeal deal, String message) {
            this.drink = drink;
            this.deal = deal;
            this.message = message;
        }

        static DetailView success(Drink drink, GroupDeal deal) {
            return new DetailView(drink, deal, null);
        }

        static DetailView error(String message) {
            return new DetailView(null, null, message);
        }

        public boolean isSuccess() { return message == null; }
        public Drink getDrink() { return drink; }
        public GroupDeal getDeal() { return deal; }
        public String getMessage() { return message; }
    }

    /** 加购结果：失败携带提示文案 */
    public static class CartResult {
        private final String message;

        private CartResult(String message) {
            this.message = message;
        }

        static CartResult success() {
            return new CartResult(null);
        }

        static CartResult error(String message) {
            return new CartResult(message);
        }

        public boolean isSuccess() { return message == null; }
        public String getMessage() { return message; }
    }
}
