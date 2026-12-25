<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>购物车 - 奶茶店</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0; }
        .box { max-width: 720px; margin: 40px auto; background: #fff; padding: 30px 36px;
               border-radius: 12px; box-shadow: 0 4px 16px rgba(0,0,0,.08); }
        h2 { color: #b5651d; margin-bottom: 18px; }
        .msg { color: #e74c3c; margin-bottom: 12px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 10px 6px; text-align: center; border-bottom: 1px solid #f0f0f0; }
        th { color: #999; font-weight: normal; }
        .total { text-align: right; font-size: 17px; margin: 16px 0; color: #5a3b1e; }
        .total b { color: #d2691e; font-size: 22px; }
        .ops { text-align: right; }
        .btn { display: inline-block; padding: 9px 26px; border-radius: 20px; text-decoration: none;
               font-size: 14px; margin-left: 8px; border: none; cursor: pointer; font-family: inherit; }
        .btn-pay { background: #d2691e; color: #fff; }
        .btn-light { background: #f0f0f0; color: #666; }
        .del { color: #e74c3c; text-decoration: none; font-size: 13px; border: none;
               background: none; padding: 0; cursor: pointer; font-family: inherit; }
        .deal-tag { display: inline-block; background: #e74c3c; color: #fff; font-size: 11px;
                    padding: 1px 6px; border-radius: 8px; margin-right: 4px; vertical-align: middle; }
        .empty { text-align: center; color: #999; padding: 40px 0; }
    </style>
</head>
<body>
<div class="box">
    <h2>我的购物车</h2>
    <div class="msg"><c:out value="${msg}"/></div>
    <c:if test="${empty cart}">
        <div class="empty">购物车空空如也，快去挑一杯吧~
            <p><a href="menu.action" style="color:#d2691e">去点单 &rarr;</a></p>
        </div>
    </c:if>
    <c:if test="${not empty cart}">
        <table>
            <tr><th>饮品</th><th>规格</th><th>数量</th><th>小计</th><th>操作</th></tr>
            <c:forEach items="${cart}" var="item" varStatus="st">
                <tr>
                    <td>
                        <c:if test="${item.dealId != null}"><span class="deal-tag">团购</span></c:if>
                        <c:out value="${item.drinkName}"/>
                    </td>
                    <td><c:out value="${item.spec}"/></td>
                    <td>x${item.quantity} 杯</td>
                    <td style="color:#d2691e">&yen;${item.subtotal}</td>
                    <td>
                        <form action="cart_remove.action" method="post" style="display:inline">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="index" value="${st.index}">
                            <button type="submit" class="del">移除</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
        <div class="total">合计：<b>&yen;<c:forEach items="${cart}" var="item" varStatus="st"><c:set var="t" value="${t + item.subtotal}"/></c:forEach><c:out value="${t}"/></b></div>
        <div class="ops">
            <form action="cart_clear.action" method="post" style="display:inline">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <button type="submit" class="btn btn-light">清空</button>
            </form>
            <a class="btn btn-light" href="menu.action">继续点单</a>
            <a class="btn btn-pay" href="order_confirm.action">去结算 &rarr;</a>
        </div>
    </c:if>
</div>
</body>
</html>
