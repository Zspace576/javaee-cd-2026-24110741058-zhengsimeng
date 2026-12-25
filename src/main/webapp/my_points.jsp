<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>我的积分 - 奶茶店</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0; }
        nav { background: #fff; padding: 14px 40px; display: flex; justify-content: space-between;
              align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,.06); }
        .logo { font-size: 20px; font-weight: bold; color: #b5651d; }
        nav a { color: #666; text-decoration: none; margin-left: 18px; font-size: 14px; }
        .box { max-width: 760px; margin: 30px auto; background: #fff; padding: 26px 32px;
               border-radius: 12px; box-shadow: 0 4px 16px rgba(0,0,0,.08); }
        h2 { color: #b5651d; margin-bottom: 16px; font-size: 20px; }
        .balance { font-size: 15px; margin-bottom: 18px; }
        .balance b { color: #d2691e; font-size: 26px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 10px 6px; text-align: center; border-bottom: 1px solid #f0f0f0; }
        th { color: #999; font-weight: normal; }
        .plus { color: #27ae60; }
        .minus { color: #e74c3c; }
        .empty { text-align: center; color: #999; padding: 40px 0; }
    </style>
</head>
<body>
<nav>
    <div class="logo">奶茶店点单系统</div>
    <div>
        <a href="menu.action">菜单</a>
        <a href="my_orders.action">我的订单</a>
        <a href="logout.action">退出</a>
    </div>
</nav>

<div class="box">
    <h2>我的积分</h2>
    <div class="balance">当前积分余额：<b>${sessionScope.member.points}</b> 分（100 分 = 1 元）</div>
    <c:if test="${empty logs}">
        <div class="empty">暂无积分记录，点单消费即可获得积分</div>
    </c:if>
    <c:if test="${not empty logs}">
        <table>
            <tr><th>时间</th><th>关联订单</th><th>变动</th><th>余额</th><th>备注</th></tr>
            <c:forEach items="${logs}" var="log">
                <tr>
                    <td><c:out value="${log.createTime}"/></td>
                    <td>${log.orderId != null ? '#' : ''}${log.orderId == null ? '-' : log.orderId}</td>
                    <td class="${log.change > 0 ? 'plus' : 'minus'}">${log.change > 0 ? '+' : ''}${log.change}</td>
                    <td>${log.balance}</td>
                    <td><c:out value="${log.remark}"/></td>
                </tr>
            </c:forEach>
        </table>
    </c:if>
</div>
</body>
</html>
