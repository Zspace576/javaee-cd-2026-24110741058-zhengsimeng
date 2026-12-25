<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>选规格 - <c:out value="${drink.name}"/></title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0;
               display: flex; justify-content: center; padding-top: 60px; }
        .box { background: #fff; padding: 36px 44px; border-radius: 12px; width: 400px;
               box-shadow: 0 4px 16px rgba(0,0,0,.08); }
        h2 { color: #b5651d; margin-bottom: 4px; }
        .price { color: #d2691e; font-size: 22px; font-weight: bold; margin-bottom: 20px; }
        .deal-tip { background: #fdf2f2; border: 1px dashed #e74c3c; border-radius: 8px;
                    padding: 12px 14px; margin-bottom: 16px; font-size: 13px; color: #e74c3c; }
        .deal-tip b { font-size: 18px; }
        label { display: block; font-size: 14px; color: #666; margin: 14px 0 6px; }
        .cups { display: flex; gap: 12px; }
        .cups label { margin: 0; flex: 1; border: 1px solid #ddd; border-radius: 6px;
                      padding: 10px; text-align: center; cursor: pointer; color: #333; }
        .cups input { margin-right: 6px; }
        select, input[type=number] { width: 100%; padding: 9px; border: 1px solid #ddd; border-radius: 6px; }
        button { margin-top: 24px; width: 100%; padding: 12px; background: #d2691e; color: #fff;
                 border: none; border-radius: 24px; cursor: pointer; font-size: 16px; }
        button:hover { background: #b5571a; }
        a { display: block; text-align: center; margin-top: 14px; color: #999; font-size: 13px; }
    </style>
</head>
<body>
<div class="box">
    <img src="${pageContext.request.contextPath}/${fn:escapeXml(deal != null ? deal.image : drink.image)}" alt="${fn:escapeXml(drink.name)}"
         style="width: 180px; height: 180px; object-fit: cover; border-radius: 12px; display: block; margin: 0 auto 14px;">
    <h2 style="text-align: center;"><c:out value="${deal != null ? deal.name : drink.name}"/></h2>

    <c:choose>
        <c:when test="${deal != null}">
            <div class="price" style="text-align: center;">
                &yen;<fmt:formatNumber value="${deal.groupPrice}" pattern="#0.00"/>
                <span style="font-size: 13px; color: #bbb; text-decoration: line-through; font-weight: normal;">
                    原价 &yen;<fmt:formatNumber value="${deal.groupPrice + deal.saveAmount}" pattern="#0.00"/>
                </span>
            </div>
            <div class="deal-tip">
                团购价 <b>&yen;<fmt:formatNumber value="${deal.groupPrice}" pattern="#0.00"/></b>
                ，含 ${deal.originalQty} 杯（${deal.cupType == 'L' ? '大杯' : '中杯'}），
                立省 &yen;<fmt:formatNumber value="${deal.saveAmount}" pattern="#0.00"/>
                ，剩余 <b>${deal.stock}</b> 份
            </div>
        </c:when>
        <c:otherwise>
            <div class="price" style="text-align: center;">&yen;${drink.price} 起</div>
        </c:otherwise>
    </c:choose>

    <form action="cart_add.action" method="post">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="drinkId" value="${drink.id}">
        <c:if test="${deal != null}">
            <input type="hidden" name="dealId" value="${deal.id}">
        </c:if>
        <c:if test="${deal == null}">
            <label>杯型</label>
            <div class="cups">
                <label><input type="radio" name="cup" value="M" checked>中杯 &yen;${drink.price}</label>
                <label><input type="radio" name="cup" value="L">大杯 &yen;${drink.price + 3}</label>
            </div>
        </c:if>
        <label>甜度</label>
        <select name="sweet">
            <option>正常糖</option>
            <option>七分糖</option>
            <option>三分糖</option>
            <option>无糖</option>
        </select>
        <label>冰量</label>
        <select name="ice">
            <option>正常冰</option>
            <option>少冰</option>
            <option>去冰</option>
            <option>热饮</option>
        </select>
        <c:choose>
            <c:when test="${deal != null}">
                <label>团购券数量（1 份 = ${deal.originalQty} 杯）</label>
                <input type="number" name="quantity" value="1" min="1" max="${deal.stock}">
            </c:when>
            <c:otherwise>
                <label>数量</label>
                <input type="number" name="quantity" value="1" min="1" max="20">
            </c:otherwise>
        </c:choose>
        <button type="submit">${deal != null ? '购买团购券' : '加入购物车'}</button>
    </form>
    <a href="menu.action">&larr; 返回菜单</a>
</div>
</body>
</html>
