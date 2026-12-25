<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>操作日志 - 管理端</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #f4f5f7; }
        nav { background: #2c3e50; padding: 14px 40px; display: flex; justify-content: space-between; align-items: center; }
        .logo { color: #fff; font-weight: bold; }
        nav a { color: #bbb; text-decoration: none; margin-left: 18px; font-size: 14px; }
        nav a:hover, nav a.active { color: #fff; }
        .wrap { max-width: 1100px; margin: 30px auto; padding: 0 20px; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; box-shadow: 0 2px 8px rgba(0,0,0,.05); }
        h3 { margin-bottom: 14px; color: #2c3e50; font-size: 16px; }
        .filter { margin-bottom: 14px; }
        .filter a { display: inline-block; padding: 5px 14px; border: 1px solid #ddd; border-radius: 14px;
                    color: #666; text-decoration: none; font-size: 13px; margin-right: 6px; }
        .filter a.active { background: #2c3e50; color: #fff; border-color: #2c3e50; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 10px 6px; text-align: center; border-bottom: 1px solid #eee; }
        th { background: #fafafa; color: #666; }
        .tag { padding: 2px 10px; border-radius: 10px; font-size: 12px; }
        .tag-登录 { background: #eaf4ff; color: #3498db; }
        .tag-饮品 { background: #f0fff4; color: #27ae60; }
        .tag-订单 { background: #fff6e5; color: #e67e22; }
        .tag-库存 { background: #fdf0ff; color: #8e44ad; }
        .tag-会员 { background: #fdeaea; color: #e74c3c; }
        .tag-分类 { background: #fffde5; color: #d4a017; }
        .empty { text-align: center; color: #999; padding: 30px; }
    </style>
</head>
<body>
<nav>
    <div class="logo">管理端</div>
    <div>
        <a href="menu.action">饮品管理</a>
        <a href="groupDeals.action">团购管理</a>
        <a href="orders.action">订单处理</a>
        <a href="stock.action">库存管理</a>
        <a href="members.action">会员管理</a>
        <a href="logs.action" class="active">操作日志</a>
        <a href="${pageContext.request.contextPath}/index.jsp">回前台</a>
    </div>
</nav>

<div class="wrap">
    <div class="panel">
        <h3>管理员操作日志（共 ${logs.size()} 条）</h3>
        <div class="filter">
            <a href="logs.action" class="${param.module == null ? 'active' : ''}">全部</a>
            <a href="logs.action?module=登录" class="${param.module == '登录' ? 'active' : ''}">登录</a>
            <a href="logs.action?module=饮品" class="${param.module == '饮品' ? 'active' : ''}">饮品</a>
            <a href="logs.action?module=分类" class="${param.module == '分类' ? 'active' : ''}">分类</a>
            <a href="logs.action?module=订单" class="${param.module == '订单' ? 'active' : ''}">订单</a>
            <a href="logs.action?module=库存" class="${param.module == '库存' ? 'active' : ''}">库存</a>
            <a href="logs.action?module=会员" class="${param.module == '会员' ? 'active' : ''}">会员</a>
        </div>

        <c:if test="${empty logs}">
            <div class="empty">暂无日志记录</div>
        </c:if>
        <c:if test="${not empty logs}">
            <table>
                <tr><th>时间</th><th>操作人</th><th>模块</th><th>动作</th><th>操作对象</th><th>详情</th><th>IP</th></tr>
                <c:forEach items="${logs}" var="l">
                    <tr>
                        <td><c:out value="${l.createTime}"/></td>
                        <td><c:out value="${l.operator}"/></td>
                        <td><span class="tag tag-${fn:escapeXml(l.module)}"><c:out value="${l.module}"/></span></td>
                        <td><c:out value="${l.action}"/></td>
                        <td><c:out value="${l.target}"/></td>
                        <td style="text-align:left;"><c:out value="${l.detail}"/></td>
                        <td><c:out value="${l.ip}"/></td>
                    </tr>
                </c:forEach>
            </table>
        </c:if>
    </div>
</div>
</body>
</html>
