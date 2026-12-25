<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>确认订单 - 奶茶店</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0; }
        .box { max-width: 640px; margin: 40px auto; background: #fff; padding: 30px 36px;
               border-radius: 12px; box-shadow: 0 4px 16px rgba(0,0,0,.08); }
        h2 { color: #b5651d; margin-bottom: 18px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; margin-bottom: 16px; }
        th, td { padding: 9px 6px; text-align: center; border-bottom: 1px solid #f0f0f0; }
        th { color: #999; font-weight: normal; }
        .row { display: flex; justify-content: space-between; align-items: center;
               margin: 14px 0; font-size: 15px; }
        .points-box { background: #faf6f0; border-radius: 8px; padding: 14px 16px; margin: 14px 0; }
        .points-box small { color: #999; display: block; margin-top: 4px; }
        .points-box input { width: 130px; padding: 7px; border: 1px solid #ddd; border-radius: 6px; }
        .total { text-align: right; font-size: 16px; color: #5a3b1e; }
        .total b { color: #d2691e; font-size: 24px; }
        button { width: 100%; margin-top: 18px; padding: 12px; background: #d2691e; color: #fff;
                 border: none; border-radius: 24px; cursor: pointer; font-size: 16px; }
        button:hover { background: #b5571a; }
        a { display: block; text-align: center; margin-top: 12px; color: #999; font-size: 13px; }
    </style>
</head>
<body>
<div class="box">
    <h2>确认订单</h2>
    <table>
        <tr><th>饮品</th><th>规格</th><th>数量</th><th>小计</th></tr>
        <c:forEach items="${cart}" var="item">
            <tr>
                <td><c:if test="${item.dealId != null}"><span style="display:inline-block;background:#e74c3c;color:#fff;font-size:11px;padding:1px 6px;border-radius:8px;margin-right:4px;">团购</span></c:if><c:out value="${item.drinkName}"/></td>
                <td><c:out value="${item.spec}"/></td>
                <td>x${item.quantity} 杯</td>
                <td style="color:#d2691e">&yen;${item.subtotal}</td>
            </tr>
        </c:forEach>
    </table>

    <div class="points-box">
        使用积分抵扣：
        <input type="number" id="usePoints" name="usePoints" min="0" step="100"
               max="${sessionScope.member.points}" value="0"> 分
        <small>当前积分 ${sessionScope.member.points} 分，100 积分 = 1 元，抵扣后实付仍可获得新积分</small>
    </div>

    <div class="row">
        <span>合计金额</span>
        <span>&yen;${total}</span>
    </div>
    <div class="row">
        <span>预计支付</span>
        <b style="color:#d2691e" id="payPreview">&yen;${total}</b>
    </div>

    <form action="order_submit.action" method="post" id="payForm">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="usePoints" id="usePointsInput" value="0">
        <button type="submit">模拟支付，提交订单</button>
    </form>
    <a href="cart.action">&larr; 返回购物车</a>
</div>

<script>
    // 前端预览：100 积分 = 1 元
    var total = ${total};
    var myPoints = ${sessionScope.member.points};
    document.getElementById('usePoints').addEventListener('input', function () {
        var v = parseInt(this.value) || 0;
        if (v > myPoints) { v = myPoints; this.value = v; }
        if (v > total * 100) { v = Math.floor(total * 100); this.value = v; }
        if (v < 0) { v = 0; this.value = 0; }
        document.getElementById('usePointsInput').value = v;
        document.getElementById('payPreview').innerText = '¥' + (total - v / 100).toFixed(2);
    });
    document.getElementById('payForm').addEventListener('submit', function () {
        document.getElementById('usePointsInput').value = document.getElementById('usePoints').value;
    });
</script>
</body>
</html>
