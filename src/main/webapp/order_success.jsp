<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>下单成功 - 奶茶店</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0;
               display: flex; justify-content: center; padding-top: 60px; }
        .box { background: #fff; padding: 40px 50px; border-radius: 12px; width: 460px;
               box-shadow: 0 4px 16px rgba(0,0,0,.08); text-align: center; }
        .icon { font-size: 52px; }
        h2 { color: #27ae60; margin: 10px 0 20px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; margin-bottom: 16px; }
        th, td { padding: 8px 4px; text-align: center; border-bottom: 1px solid #f0f0f0; }
        th { color: #999; font-weight: normal; }
        .info { text-align: left; background: #faf6f0; border-radius: 8px; padding: 14px 18px;
                font-size: 14px; line-height: 2; margin-bottom: 18px; }
        .info b { color: #d2691e; }
        a { display: inline-block; padding: 10px 30px; background: #d2691e; color: #fff;
            border-radius: 20px; text-decoration: none; font-size: 14px; margin: 6px; }
    </style>
</head>
<body>
<div class="box">
    <div class="icon">&#127870;</div>
    <h2>下单成功，正在制作中</h2>
    <div class="info">
        订单号：<b>#${order.id}</b><br>
        支付金额：<b>&yen;${order.payAmount}</b>
        （抵扣 ${order.deductPoints} 积分）<br>
        本单获得：<b>${order.earnPoints}</b> 积分<br>
        当前积分余额：<b>${sessionScope.member.points}</b> 分
    </div>
    <table>
        <tr><th>饮品</th><th>规格</th><th>数量</th><th>小计</th></tr>
        <c:forEach items="${items}" var="item">
            <tr>
                <td><c:if test="${item.dealId != null}"><span style="display:inline-block;background:#e74c3c;color:#fff;font-size:11px;padding:1px 6px;border-radius:8px;margin-right:4px;">团购</span></c:if><c:out value="${item.drinkName}"/></td>
                <td><c:out value="${item.spec}"/></td>
                <td>x${item.quantity} 杯</td>
                <td>&yen;${item.subtotal}</td>
            </tr>
        </c:forEach>
    </table>
    <a href="menu.action">继续点单</a>
    <a href="my_orders.action">我的订单</a>
</div>
</body>
</html>
