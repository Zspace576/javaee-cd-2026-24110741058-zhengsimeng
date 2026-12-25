<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>订单详情 #${order.id} - 奶茶店</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0;
               display: flex; justify-content: center; padding-top: 50px; }
        .box { background: #fff; padding: 32px 40px; border-radius: 12px; width: 520px;
               box-shadow: 0 4px 16px rgba(0,0,0,.08); }
        h2 { color: #b5651d; margin-bottom: 4px; font-size: 20px; }
        .status { color: #999; font-size: 13px; margin-bottom: 16px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; margin-bottom: 14px; }
        th, td { padding: 9px 4px; text-align: center; border-bottom: 1px solid #f0f0f0; }
        th { color: #999; font-weight: normal; }
        .sum { text-align: right; font-size: 14px; line-height: 2; color: #5a3b1e; }
        .sum b { color: #d2691e; font-size: 18px; }
        a { display: block; text-align: center; margin-top: 16px; color: #999; font-size: 13px; }
    </style>
</head>
<body>
<div class="box">
    <h2>订单 #${order.id}</h2>
    <div class="status"><c:out value="${order.createTime}"/> &nbsp; 状态：
        ${order.status == 'PAID' ? '已支付' : (order.status == 'MAKING' ? '制作中' : '已完成')}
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
    <div class="sum">
        合计：&yen;${order.total}<br>
        积分抵扣：${order.deductPoints} 分<br>
        实付：<b>&yen;${order.payAmount}</b>（获 ${order.earnPoints} 积分）
    </div>
    <a href="my_orders.action">&larr; 返回我的订单</a>
</div>
</body>
</html>
