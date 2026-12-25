<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>编辑饮品 - 管理端</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #f4f5f7;
               display: flex; justify-content: center; padding-top: 80px; }
        .box { background: #fff; padding: 36px 44px; border-radius: 8px;
               box-shadow: 0 2px 10px rgba(0,0,0,.07); width: 380px; }
        h3 { color: #2c3e50; margin-bottom: 18px; }
        label { display: block; font-size: 13px; color: #666; margin: 12px 0 4px; }
        input, select { width: 100%; padding: 9px; border: 1px solid #ddd; border-radius: 4px; }
        button { margin-top: 20px; width: 100%; padding: 10px; background: #3498db; color: #fff;
                 border: none; border-radius: 4px; cursor: pointer; font-size: 15px; }
        a { display: block; text-align: center; margin-top: 12px; color: #999; font-size: 13px; }
    </style>
</head>
<body>
<div class="box">
    <h3>编辑饮品：<c:out value="${drink.name}"/></h3>
    <form action="drink_update.action" method="post">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="drink.id" value="${drink.id}">
        <label>饮品名称</label>
        <input type="text" name="drink.name" value="${fn:escapeXml(drink.name)}" required>
        <label>分类</label>
        <select name="drink.categoryId">
            <c:forEach items="${categories}" var="c">
                <option value="${c.id}" ${drink.categoryId == c.id ? 'selected' : ''}><c:out value="${c.name}"/></option>
            </c:forEach>
        </select>
        <label>价格（元）</label>
        <input type="number" name="drink.price" step="0.5" min="1" value="${drink.price}" required>
        <label>库存（杯）</label>
        <input type="number" name="drink.stock" min="0" value="${drink.stock}" required>
        <button type="submit">保存修改</button>
    </form>
    <a href="menu.action">返回列表</a>
</div>
</body>
</html>
