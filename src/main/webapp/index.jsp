<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>奶茶店 - 首页</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0; }
        nav { background: #fff; padding: 14px 40px; display: flex; justify-content: space-between;
              align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,.06); }
        .logo { font-size: 20px; font-weight: bold; color: #b5651d; }
        nav a { color: #666; text-decoration: none; margin-left: 18px; font-size: 14px; }
        nav a:hover { color: #d2691e; }
        .hero { text-align: center; padding: 120px 20px 0; }
        .hero h1 { font-size: 34px; color: #5a3b1e; margin-bottom: 12px; }
        .hero p { color: #999; margin-bottom: 36px; }
        .btn { display: inline-block; background: #d2691e; color: #fff; padding: 12px 44px;
               border-radius: 24px; text-decoration: none; font-size: 16px; }
        .btn:hover { background: #b5571a; }
        .welcome { color: #b5651d; }
    </style>
</head>
<body>
<nav>
    <div class="logo">奶茶店点单系统</div>
    <div>
        <%-- 已登录：显示昵称与积分；未登录：显示登录/注册 --%>
        <c:if test="${sessionScope.member != null}">
            <span class="welcome"><c:out value="${sessionScope.member.nickname}"/>（积分：${sessionScope.member.points}）</span>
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

<div class="hero">
    <h1>新鲜好茶，每一杯都用心</h1>
    <p>注册会员即可积分抵现，好喝又划算</p>
    <a class="btn" href="menu.action">开始点单</a>
</div>
</body>
</html>
