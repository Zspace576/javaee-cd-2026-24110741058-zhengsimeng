<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>会员管理 - 管理端</title>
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
        h3 { margin-bottom: 14px; color: #2c3e50; font-size: 16px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 10px 6px; text-align: center; border-bottom: 1px solid #eee; }
        th { background: #fafafa; color: #666; }
        .tag { padding: 2px 10px; border-radius: 10px; font-size: 12px; }
        .tag-ok { background: #eafaf1; color: #27ae60; }
        .tag-ban { background: #fdeaea; color: #e74c3c; }
        .btn { display: inline-block; padding: 4px 14px; border-radius: 4px; text-decoration: none;
               font-size: 13px; color: #fff; border: none; cursor: pointer; font-family: inherit; }
        .btn-ban { background: #e74c3c; }
        .btn-ok { background: #27ae60; }
        .none { color: #ccc; }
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
        <a href="members.action" class="active">会员管理</a>
        <a href="${pageContext.request.contextPath}/index.jsp">回前台</a>
    </div>
</nav>

<div class="wrap">
    <div class="panel">
        <h3>会员列表（共 ${members.size()} 人）</h3>
        <table>
            <tr><th>ID</th><th>手机号</th><th>昵称</th><th>积分</th><th>角色</th><th>状态</th><th>注册时间</th><th>操作</th></tr>
            <c:forEach items="${members}" var="m">
                <tr>
                    <td>${m.id}</td>
                    <td><c:out value="${m.phone}"/></td>
                    <td><c:out value="${m.nickname}"/></td>
                    <td>${m.points}</td>
                    <td>${m.role == 'admin' ? '管理员' : '会员'}</td>
                    <td>
                        <span class="tag ${m.status == 1 ? 'tag-ok' : 'tag-ban'}">
                            ${m.status == 1 ? '正常' : '已禁用'}
                        </span>
                    </td>
                    <td><c:out value="${m.createTime}"/></td>
                    <td>
                        <c:if test="${m.role != 'admin'}">
                            <form action="member_toggle.action" method="post" style="display:inline">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${m.id}">
                                <button type="submit" class="btn ${m.status == 1 ? 'btn-ban' : 'btn-ok'}">${m.status == 1 ? '禁用' : '启用'}</button>
                            </form>
                        </c:if>
                        <c:if test="${m.role == 'admin'}">
                            <span class="none">—</span>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </div>
</div>
</body>
</html>
