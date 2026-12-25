<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>我的订单 - 奶茶店</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0; }
        nav { background: #fff; padding: 14px 40px; display: flex; justify-content: space-between;
              align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,.06); }
        .logo { font-size: 20px; font-weight: bold; color: #b5651d; }
        nav a { color: #666; text-decoration: none; margin-left: 18px; font-size: 14px; }
        .box { max-width: 860px; margin: 30px auto; background: #fff; padding: 26px 32px;
               border-radius: 12px; box-shadow: 0 4px 16px rgba(0,0,0,.08); }
        h2 { color: #b5651d; margin-bottom: 16px; font-size: 20px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 10px 6px; text-align: center; border-bottom: 1px solid #f0f0f0; }
        th { color: #999; font-weight: normal; }
        .tag { padding: 2px 10px; border-radius: 10px; font-size: 12px; }
        .tag-PAID { background: #eaf4ff; color: #3498db; }
        .tag-MAKING { background: #fff6e5; color: #e67e22; }
        .tag-DONE { background: #eafaf1; color: #27ae60; }
        .detail { color: #d2691e; text-decoration: none; font-size: 13px; }
        .empty { text-align: center; color: #999; padding: 40px 0; }
    </style>
</head>
<body>
<nav>
    <div class="logo">奶茶店点单系统</div>
    <div>
        <span style="color:#b5651d"><c:out value="${sessionScope.member.nickname}"/>（积分：${sessionScope.member.points}）</span>
        <a href="menu.action">菜单</a>
        <a href="my_points.action">我的积分</a>
        <a href="logout.action">退出</a>
    </div>
</nav>

<div class="box">
    <h2>我的订单</h2>
    <c:if test="${empty orders}">
        <div class="empty">还没有订单，<a href="menu.action" style="color:#d2691e">去点第一杯</a></div>
    </c:if>
    <c:if test="${not empty orders}">
        <table>
            <tr><th>订单号</th><th>下单时间</th><th>总额</th><th>积分抵扣</th><th>实付</th><th>获积分</th><th>状态</th><th>明细</th></tr>
            <c:forEach items="${orders}" var="o">
                <tr>
                    <td>#${o.id}</td>
                    <td><c:out value="${o.createTime}"/></td>
                    <td>&yen;${o.total}</td>
                    <td>${o.deductPoints}分</td>
                    <td style="color:#d2691e">&yen;${o.payAmount}</td>
                    <td>+${o.earnPoints}</td>
                    <td>
                        <span class="tag tag-${o.status}">
                            ${o.status == 'PAID' ? '已支付' : (o.status == 'MAKING' ? '制作中' : '已完成')}
                        </span>
                    </td>
                    <td><a class="detail" href="order_detail.action?orderId=${o.id}">查看</a></td>
                </tr>
            </c:forEach>
        </table>
    </c:if>
</div>
</body>
</html>
