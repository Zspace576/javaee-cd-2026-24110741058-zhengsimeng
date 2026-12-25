<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>团购活动管理 - 管理端</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #f4f5f7; }
        nav { background: #2c3e50; padding: 14px 40px; display: flex; justify-content: space-between;
              align-items: center; }
        .logo { color: #fff; font-weight: bold; }
        nav a { color: #bbb; text-decoration: none; margin-left: 18px; font-size: 14px; }
        nav a:hover, nav a.active { color: #fff; }
        .wrap { max-width: 1080px; margin: 30px auto; padding: 0 20px; }
        .panel { background: #fff; border-radius: 8px; padding: 24px; margin-bottom: 24px;
                 box-shadow: 0 2px 8px rgba(0,0,0,.05); }
        .panel h3 { margin-bottom: 14px; color: #2c3e50; font-size: 16px; }
        .msg { color: #e74c3c; margin-bottom: 10px; font-size: 13px; }
        .rule { color: #999; font-size: 12px; margin-bottom: 12px; }
        table { width: 100%; border-collapse: collapse; font-size: 14px; }
        th, td { padding: 10px 6px; text-align: center; border-bottom: 1px solid #eee; }
        th { background: #fafafa; color: #666; }
        .tag { padding: 2px 10px; border-radius: 10px; font-size: 12px; background: #eafaf1; color: #27ae60; }
        form.inline { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; }
        form.inline input, form.inline select { padding: 7px; border: 1px solid #ddd; border-radius: 4px; }
        form.inline button { padding: 7px 18px; background: #27ae60; color: #fff; border: none;
                             border-radius: 4px; cursor: pointer; }
        .save { color: #e74c3c; }
        .empty { text-align: center; color: #999; padding: 30px; }
    </style>
</head>
<body>
<nav>
    <div class="logo">管理端</div>
    <div>
        <a href="menu.action">饮品管理</a>
        <a href="groupDeals.action" class="active">团购管理</a>
        <a href="orders.action">订单处理</a>
        <a href="stock.action">库存管理</a>
        <a href="members.action">会员管理</a>
        <a href="${pageContext.request.contextPath}/index.jsp">回前台</a>
    </div>
</nav>

<div class="wrap">
    <div class="panel">
        <h3>新增团购活动</h3>
        <div class="msg"><c:out value="${msg}"/></div>
        <div class="rule">业务规则：团购杯数至少 2 杯；团购价必须低于原价合计（大杯每杯加 3 元），立省金额由服务端自动计算。</div>
        <form action="group_deal_add.action" method="post" class="inline">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="text" name="deal.name" placeholder="团购名称，如：珍珠奶茶 3 杯团购" size="30" required>
            <select name="deal.drinkId" required>
                <option value="">选择饮品</option>
                <c:forEach items="${drinks}" var="d">
                    <option value="${d.id}"><c:out value="${d.name}"/>（&yen;${d.price}）</option>
                </c:forEach>
            </select>
            <select name="deal.cupType">
                <option value="M">中杯</option>
                <option value="L">大杯</option>
            </select>
            <input type="number" name="deal.originalQty" min="2" value="3" placeholder="杯数" style="width:80px" required>
            <input type="number" name="deal.groupPrice" step="0.5" min="0.5" placeholder="团购价(元)" style="width:110px" required>
            <input type="number" name="deal.stock" min="0" value="50" placeholder="券数量" style="width:90px">
            <button type="submit">添加团购</button>
        </form>
    </div>

    <div class="panel">
        <h3>团购活动列表（共 ${deals.size()} 个）</h3>
        <c:if test="${empty deals}">
            <div class="empty">暂无团购活动</div>
        </c:if>
        <c:if test="${not empty deals}">
            <table>
                <tr>
                    <th>ID</th><th>图片</th><th>团购名称</th><th>关联饮品</th><th>杯型</th>
                    <th>原价合计</th><th>团购价</th><th>立省</th><th>剩余</th><th>状态</th><th>创建时间</th>
                </tr>
                <c:forEach items="${deals}" var="g">
                    <tr>
                        <td>${g.id}</td>
                        <td><img src="${pageContext.request.contextPath}/${fn:escapeXml(g.image)}" alt="${fn:escapeXml(g.name)}"
                                 style="width:44px;height:44px;object-fit:cover;border-radius:6px;vertical-align:middle;"></td>
                        <td><c:out value="${g.name}"/></td>
                        <td><c:out value="${g.drinkName}"/></td>
                        <td><c:out value="${g.cupType}"/></td>
                        <td>&yen;<fmt:formatNumber value="${g.groupPrice + g.saveAmount}" pattern="#0.00"/></td>
                        <td>&yen;<fmt:formatNumber value="${g.groupPrice}" pattern="#0.00"/></td>
                        <td class="save">&yen;<fmt:formatNumber value="${g.saveAmount}" pattern="#0.00"/></td>
                        <td>${g.stock}</td>
                        <td><span class="tag">${g.status == 1 ? '上架' : '下架'}</span></td>
                        <td>${g.createTime}</td>
                    </tr>
                </c:forEach>
            </table>
        </c:if>
    </div>
</div>
</body>
</html>
