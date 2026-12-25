<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>库存管理 - 管理端</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #f4f5f7; }
        nav { background: #2c3e50; padding: 14px 40px; display: flex; justify-content: space-between;
              align-items: center; }
        .logo { color: #fff; font-weight: bold; }
        nav a { color: #bbb; text-decoration: none; margin-left: 18px; font-size: 14px; }
        nav a:hover, nav a.active { color: #fff; }
        .wrap { max-width: 900px; margin: 30px auto; padding: 0 20px; }
        .panel { background: #fff; border-radius: 8px; padding: 24px;
                 box-shadow: 0 2px 8px rgba(0,0,0,.05); }
        h3 { margin-bottom: 6px; color: #2c3e50; font-size: 16px; }
        .warn-tip { color: #e74c3c; font-size: 13px; margin-bottom: 14px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 10px 6px; text-align: center; border-bottom: 1px solid #eee; }
        th { background: #fafafa; color: #666; }
        .low { color: #e74c3c; font-weight: bold; }
        .ok { color: #27ae60; }
        input { width: 90px; padding: 6px; border: 1px solid #ddd; border-radius: 4px; }
        button { padding: 6px 16px; background: #3498db; color: #fff; border: none;
                 border-radius: 4px; cursor: pointer; font-size: 13px; }
    </style>
</head>
<body>
<nav>
    <div class="logo">管理端</div>
    <div>
        <a href="menu.action">饮品管理</a>
        <a href="groupDeals.action">团购管理</a>
        <a href="orders.action">订单处理</a>
        <a href="stock.action" class="active">库存管理</a>
        <a href="members.action">会员管理</a>
        <a href="${pageContext.request.contextPath}/index.jsp">回前台</a>
    </div>
</nav>

<div class="wrap">
    <div class="panel">
        <h3>库存列表</h3>
        <c:set var="lowCount" value="0"/>
        <c:forEach items="${drinks}" var="d">
            <c:if test="${d.stock <= 10}"><c:set var="lowCount" value="${lowCount + 1}"/></c:if>
        </c:forEach>
        <c:if test="${lowCount > 0}">
            <div class="warn-tip">预警：${lowCount} 款饮品库存不足 10 杯（红色标记），请及时补货</div>
        </c:if>
        <table>
            <tr><th>ID</th><th>饮品</th><th>分类</th><th>价格</th><th>当前库存</th><th>补货 / 调整</th></tr>
            <c:forEach items="${drinks}" var="d">
                <tr>
                    <td>${d.id}</td>
                    <td><c:out value="${d.name}"/></td>
                    <td><c:out value="${d.categoryName}"/></td>
                    <td>&yen;${d.price}</td>
                    <td class="${d.stock <= 10 ? 'low' : 'ok'}">${d.stock} 杯${d.stock <= 10 ? '（紧张）' : ''}</td>
                    <td>
                        <form action="stock_update.action" method="post" style="display:inline">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${d.id}">
                            <input type="number" name="stock" min="0" value="${d.stock}">
                            <button type="submit">保存</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </div>
</div>
</body>
</html>
