<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>注册 - 奶茶店</title>
    <style>
        body { font-family: "Microsoft YaHei", sans-serif; background: #fdf6f0;
               display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }
        .box { background: #fff; padding: 40px 50px; border-radius: 12px;
               box-shadow: 0 4px 20px rgba(0,0,0,.08); width: 320px; text-align: center; }
        h2 { color: #b5651d; margin-top: 0; }
        input { width: 100%; box-sizing: border-box; padding: 10px; margin: 8px 0;
                border: 1px solid #ddd; border-radius: 6px; }
        button { width: 100%; padding: 10px; background: #d2691e; color: #fff;
                 border: none; border-radius: 6px; cursor: pointer; font-size: 15px; }
        button:hover { background: #b5571a; }
        .msg { color: #e74c3c; font-size: 13px; min-height: 18px; }
        a { color: #d2691e; font-size: 13px; }
    </style>
</head>
<body>
<div class="box">
    <h2>注册会员</h2>
    <div class="msg"><c:out value="${msg}"/></div>
    <form action="register.action" method="post">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="text" name="phone" placeholder="手机号（11位）" value="${fn:escapeXml(phone)}" required>
        <input type="text" name="nickname" placeholder="昵称（可不填）" value="${fn:escapeXml(nickname)}">
        <input type="password" name="password" placeholder="密码（至少6位）" required>
        <button type="submit">注 册</button>
    </form>
    <p><a href="loginPage.action">已有账号？去登录 &rarr;</a></p>
</div>
</body>
</html>
