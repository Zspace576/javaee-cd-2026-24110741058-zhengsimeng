<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>订单处理 - 管理端</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #f4f5f7; }
        nav { background: #2c3e50; padding: 14px 40px; display: flex; justify-content: space-between;
              align-items: center; }
        .logo { color: #fff; font-weight: bold; }
        nav a { color: #bbb; text-decoration: none; margin-left: 18px; font-size: 14px; }
        nav a:hover, nav a.active { color: #fff; }
        .wrap { max-width: 1050px; margin: 30px auto; padding: 0 20px; }
        .panel { background: #fff; border-radius: 8px; padding: 24px;
                 box-shadow: 0 2px 8px rgba(0,0,0,.05); }
        h3 { margin-bottom: 14px; color: #2c3e50; font-size: 16px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 10px 6px; text-align: center; border-bottom: 1px solid #eee; }
        th { background: #fafafa; color: #666; }
        .tag { padding: 2px 10px; border-radius: 10px; font-size: 12px; }
        .tag-PAID { background: #eaf4ff; color: #3498db; }
        .tag-MAKING { background: #fff6e5; color: #e67e22; }
        .tag-DONE { background: #eafaf1; color: #27ae60; }
        .btn { display: inline-block; padding: 5px 14px; border-radius: 4px; text-decoration: none;
               font-size: 13px; color: #fff; border: none; cursor: pointer; font-family: inherit; }
        .btn-make { background: #e67e22; }
        .btn-done { background: #27ae60; }
        .none { color: #ccc; }
        .empty { text-align: center; color: #999; padding: 30px; }
        .msg { background: #fdf2f2; color: #e74c3c; padding: 10px 14px; border-radius: 6px;
               margin-bottom: 14px; font-size: 13px; }
    </style>
</head>
<body>
<nav>
    <div class="logo">管理端</div>
    <div>
        <a href="menu.action">饮品管理</a>
        <a href="groupDeals.action">团购管理</a>
        <a href="orders.action" class="active">订单处理</a>
        <a href="stock.action">库存管理</a>
        <a href="members.action">会员管理</a>
        <a href="${pageContext.request.contextPath}/index.jsp">回前台</a>
    </div>
</nav>

<div class="wrap">
    <div class="panel">
        <c:if test="${not empty msg}"><div class="msg"><c:out value="${msg}"/></div></c:if>
        <h3>全部订单（共 ${orders.size()} 单）</h3>
        <c:if test="${empty orders}">
            <div class="empty">暂无订单</div>
        </c:if>
        <c:if test="${not empty orders}">
            <table>
                <tr>
                    <th>订单号</th><th>会员</th><th>下单时间</th><th>总额</th>
                    <th>积分抵扣</th><th>实付</th><th>获积分</th><th>状态</th><th>操作</th>
                </tr>
                <c:forEach items="${orders}" var="o">
                    <tr>
                        <td>#${o.id}</td>
                        <td><c:out value="${o.memberPhone}"/></td>
                        <td><c:out value="${o.createTime}"/></td>
                        <td>&yen;${o.total}</td>
                        <td>${o.deductPoints}分</td>
                        <td style="color:#d2691e">&yen;${o.payAmount}</td>
                        <td>+${o.earnPoints}</td>
                        <td><span class="tag tag-${o.status}">
                            ${o.status == 'PAID' ? '已支付' : (o.status == 'MAKING' ? '制作中' : '已完成')}
                        </span></td>
                        <td>
                            <c:if test="${o.status == 'PAID'}">
                                <form action="order_next.action" method="post" style="display:inline">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${o.id}">
                                    <button type="submit" class="btn btn-make">开始制作</button>
                                </form>
                            </c:if>
                            <c:if test="${o.status == 'MAKING'}">
                                <form action="order_next.action" method="post" style="display:inline">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${o.id}">
                                    <button type="submit" class="btn btn-done">标记完成</button>
                                </form>
                            </c:if>
                            <c:if test="${o.status == 'DONE'}">
                                <span class="none">—</span>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </c:if>
    </div>
</div>
</body>
</html>
