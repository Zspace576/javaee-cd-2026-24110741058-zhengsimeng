<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>饮品管理 - 管理端</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #f4f5f7; }
        nav { background: #2c3e50; padding: 14px 40px; display: flex; justify-content: space-between;
              align-items: center; }
        .logo { color: #fff; font-weight: bold; }
        nav a { color: #bbb; text-decoration: none; margin-left: 18px; font-size: 14px; }
        nav a:hover { color: #fff; }
        .wrap { max-width: 1000px; margin: 30px auto; padding: 0 20px; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; margin-bottom: 24px;
                 box-shadow: 0 2px 8px rgba(0,0,0,.05); }
        .panel h3 { margin-bottom: 14px; color: #2c3e50; font-size: 16px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 10px; text-align: center; border-bottom: 1px solid #eee; }
        th { background: #fafafa; color: #666; }
        .off { color: #999; }
        .btn { display: inline-block; padding: 5px 14px; border-radius: 4px; text-decoration: none;
               font-size: 13px; margin: 0 3px; border: none; cursor: pointer; font-family: inherit; }
        .btn-edit { background: #3498db; color: #fff; }
        .btn-on { background: #27ae60; color: #fff; }
        .btn-off { background: #e67e22; color: #fff; }
        form.inline { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
        form.inline input, form.inline select { padding: 7px; border: 1px solid #ddd; border-radius: 4px; }
        form.inline button { padding: 7px 18px; background: #27ae60; color: #fff; border: none;
                             border-radius: 4px; cursor: pointer; }
        .small input { width: 110px; }
        .msg { color: #e74c3c; margin-bottom: 10px; }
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
        <a href="${pageContext.request.contextPath}/index.jsp">回前台</a>
    </div>
</nav>

<div class="wrap">
    <div class="panel">
        <h3>新增饮品</h3>
        <div class="msg"><c:out value="${msg}"/></div>
        <form action="drink_add.action" method="post" class="inline">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="text" name="drink.name" placeholder="饮品名称" required>
            <select name="drink.categoryId">
                <c:forEach items="${categories}" var="c">
                    <option value="${c.id}"><c:out value="${c.name}"/></option>
                </c:forEach>
            </select>
            <input type="number" name="drink.price" step="0.5" min="1" placeholder="价格(元)" required>
            <input type="number" name="drink.stock" min="0" placeholder="库存" value="100">
            <button type="submit">添加</button>
        </form>
    </div>

    <div class="panel">
        <h3>新增分类</h3>
        <form action="category_add.action" method="post" class="inline small">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="text" name="categoryName" placeholder="分类名称" required>
            <button type="submit" style="background:#3498db">添加分类</button>
        </form>
    </div>

    <div class="panel">
        <h3>饮品列表（共 ${drinks.size()} 款）</h3>
        <table>
            <tr>
                <th>ID</th><th>图片</th><th>名称</th><th>分类</th><th>价格</th><th>库存</th><th>状态</th><th>操作</th>
            </tr>
            <c:forEach items="${drinks}" var="d">
                <tr class="${d.status == 0 ? 'off' : ''}">
                    <td>${d.id}</td>
                    <td><img src="${pageContext.request.contextPath}/${fn:escapeXml(d.image)}" alt="${fn:escapeXml(d.name)}"
                             style="width: 44px; height: 44px; object-fit: cover; border-radius: 6px; vertical-align: middle;"></td>
                    <td><c:out value="${d.name}"/></td>
                    <td><c:out value="${d.categoryName}"/></td>
                    <td>&yen;${d.price}</td>
                    <td>${d.stock}</td>
                    <td>${d.status == 1 ? '上架中' : '已下架'}</td>
                    <td>
                        <a class="btn btn-edit" href="drink_editPage.action?id=${d.id}">编辑</a>
                        <form action="drink_toggle.action" method="post" style="display:inline">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${d.id}">
                            <button type="submit" class="btn ${d.status == 1 ? 'btn-off' : 'btn-on'}">${d.status == 1 ? '下架' : '上架'}</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </div>
</div>
</body>
</html>
