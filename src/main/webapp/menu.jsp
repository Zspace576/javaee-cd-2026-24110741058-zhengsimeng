<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>菜单 - 奶茶店</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0; }
        nav { background: #fff; padding: 14px 40px; display: flex; justify-content: space-between;
              align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,.06); }
        .logo { font-size: 20px; font-weight: bold; color: #b5651d; }
        nav a { color: #666; text-decoration: none; margin-left: 18px; font-size: 14px; }
        nav a:hover { color: #d2691e; }
        .tabs { text-align: center; margin: 28px 0; }
        .tabs a { display: inline-block; padding: 8px 22px; margin: 0 6px; border-radius: 18px;
                  background: #fff; color: #666; text-decoration: none; font-size: 14px;
                  box-shadow: 0 2px 6px rgba(0,0,0,.05); }
        .tabs a.active { background: #d2691e; color: #fff; }
        .grid { display: flex; flex-wrap: wrap; gap: 22px; justify-content: center; padding: 0 40px 60px; }
        .card { background: #fff; border-radius: 12px; width: 220px; overflow: hidden;
                box-shadow: 0 3px 12px rgba(0,0,0,.07); text-align: center; }
        .card .pic { width: 100%; height: 160px; object-fit: cover; display: block; }
        .card .info { padding: 14px 16px 20px; }
        .card .name { font-size: 17px; color: #5a3b1e; font-weight: bold; margin-bottom: 6px; }
        .card .cat { font-size: 12px; color: #b5651d; background: #faf0e6; display: inline-block;
                     padding: 2px 10px; border-radius: 10px; margin-bottom: 10px; }
        .card .price { color: #d2691e; font-size: 20px; font-weight: bold; margin-bottom: 4px; }
        .card .price .origin { font-size: 13px; color: #bbb; text-decoration: line-through; margin-right: 6px; font-weight: normal; }
        .card .price .tag { display: inline-block; font-size: 11px; background: #e74c3c; color: #fff;
                            padding: 1px 6px; border-radius: 8px; margin-left: 6px; font-weight: normal; }
        .card .price .origin { font-size: 13px; color: #bbb; text-decoration: line-through; margin-right: 6px; font-weight: normal; }
        .card .price .tag { display: inline-block; font-size: 11px; background: #e74c3c; color: #fff;
                            padding: 1px 6px; border-radius: 8px; margin-left: 6px; font-weight: normal; }
        .deals { max-width: 1200px; margin: 0 auto 40px; padding: 0 40px; }
        .deals h3 { color: #e74c3c; margin-bottom: 12px; font-size: 18px; }
        .deals .deal-grid { display: flex; flex-wrap: wrap; gap: 18px; }
        .deal { background: #fff; border-radius: 12px; width: 280px; overflow: hidden;
                box-shadow: 0 3px 12px rgba(231,76,60,.12); display: flex; text-decoration: none; color: inherit; }
        .deal img { width: 90px; height: 90px; object-fit: cover; }
        .deal .dinfo { padding: 12px 14px; flex: 1; }
        .deal .dname { font-size: 14px; font-weight: bold; color: #5a3b1e; margin-bottom: 6px; }
        .deal .dprice { font-size: 18px; color: #e74c3c; font-weight: bold; }
        .deal .dprice small { font-size: 12px; color: #bbb; text-decoration: line-through; margin-left: 4px; font-weight: normal; }
        .deal .save { font-size: 12px; color: #e74c3c; margin-top: 4px; }
        .card .stock { font-size: 12px; color: #999; margin-bottom: 12px; }
        .card .stock.warn { color: #e74c3c; }
        .card a { display: inline-block; background: #d2691e; color: #fff; padding: 8px 26px;
                  border-radius: 16px; text-decoration: none; font-size: 14px; }
        .empty { text-align: center; color: #999; padding: 60px; }
    </style>
</head>
<body>
<nav>
    <div class="logo">奶茶店点单系统</div>
    <div>
        <c:if test="${sessionScope.member != null}">
            <span style="color:#b5651d"><c:out value="${sessionScope.member.nickname}"/>（积分：${sessionScope.member.points}）</span>
            <a href="my_orders.action">我的订单</a>
            <a href="my_points.action">我的积分</a>
            <a href="logout.action">退出</a>
        </c:if>
        <c:if test="${sessionScope.member == null}">
            <a href="loginPage.action">登录</a>
            <a href="registerPage.action">注册</a>
        </c:if>
        <a href="index.jsp">首页</a>
    </div>
</nav>

<%-- 分类筛选 Tab --%>
<div class="tabs">
    <a href="menu.action" class="${categoryId == null ? 'active' : ''}">全部</a>
    <c:forEach items="${categories}" var="c">
        <a href="menu.action?categoryId=${c.id}" class="${categoryId == c.id ? 'active' : ''}"><c:out value="${c.name}"/></a>
    </c:forEach>
</div>

<%-- 饮品卡片列表 --%>
<c:if test="${empty drinks}">
    <div class="empty">该分类暂无上架饮品</div>
</c:if>
<div class="grid">
    <c:forEach items="${drinks}" var="d">
        <div class="card">
            <img class="pic" src="${pageContext.request.contextPath}/${fn:escapeXml(d.image)}" alt="${fn:escapeXml(d.name)}">
            <div class="info">
                <div class="name"><c:out value="${d.name}"/></div>
                <span class="cat"><c:out value="${d.categoryName}"/></span>
                <div class="price">
                    <c:if test="${d.onSale}"><span class="origin">&yen;${d.price}</span></c:if>
                    &yen;${d.actualPrice}
                    <c:if test="${d.onSale}"><span class="tag"><fmt:formatNumber value="${d.discountRate * 10}" pattern="#.#"/>折</span></c:if>
                </div>
                <div class="stock ${d.stock <= 10 ? 'warn' : ''}">库存：${d.stock} 杯${d.stock <= 10 ? '（紧张）' : ''}</div>
                <a href="drink_detail.action?id=${d.id}">选规格 +</a>
            </div>
        </div>
    </c:forEach>
</div>

<%-- 团购专区 --%>
<c:if test="${not empty groupDeals}">
<div class="deals">
    <h3>🔥 限时团购</h3>
    <div class="deal-grid">
        <c:forEach items="${groupDeals}" var="g">
            <a class="deal" href="drink_detail.action?id=${g.drinkId}&dealId=${g.id}">
                <img src="${pageContext.request.contextPath}/${fn:escapeXml(g.image)}" alt="${fn:escapeXml(g.name)}">
                <div class="dinfo">
                    <div class="dname"><c:out value="${g.name}"/></div>
                    <div class="dprice">
                        &yen;${g.groupPrice}
                        <small>原价&yen;${g.groupPrice + g.saveAmount}</small>
                    </div>
                    <div class="save">立省 &yen;${g.saveAmount} · 剩 ${g.stock} 份</div>
                </div>
            </a>
        </c:forEach>
    </div>
</div>
</c:if>

</body>
</html>
