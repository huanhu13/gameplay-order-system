<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 - 游戏陪玩订单评价系统</title>
    <style>
        body { font-family: "Microsoft YaHei", Arial; background: #eef2f8; }
        .box { width: 360px; margin: 110px auto; background: #fff; padding: 28px 32px; border-radius: 8px;
               box-shadow: 0 4px 18px rgba(0,0,0,.08); }
        h2 { margin: 0 0 18px; font-size: 20px; color: #1f2d3d; }
        label { display: block; margin: 14px 0 6px; color: #444; }
        input { width: 100%; padding: 9px; border: 1px solid #ccd4e0; border-radius: 4px; box-sizing: border-box; }
        button { margin-top: 20px; width: 100%; padding: 11px; background: #2d6cdf; color: #fff;
                 border: 0; border-radius: 4px; font-size: 15px; cursor: pointer; }
        .error { background: #fdecea; color: #c62828; padding: 8px 12px; border-left: 4px solid #c62828; margin-bottom: 8px; }
        .tips { color: #888; font-size: 12px; margin-top: 12px; }
    </style>
</head>
<body>
<div class="box">
    <h2>游戏陪玩订单评价系统</h2>
    <c:if test="${not empty error}">
        <div class="error">${error}</div>
    </c:if>
    <c:if test="${param.logout == '1'}">
        <div class="tips">你已安全退出登录。</div>
    </c:if>
    <c:if test="${not empty param.from}">
        <div class="tips">请先登录后再访问：${param.from}</div>
    </c:if>
    <form action="${pageContext.request.contextPath}/login" method="post">
        <label>用户名</label>
        <input type="text" name="username" value="${username}" maxlength="50" required>
        <label>密码</label>
        <input type="password" name="password" maxlength="50" required>
        <button type="submit">登录</button>
    </form>
    <div class="tips">测试账号：admin / 123456</div>
</div>
</body>
</html>
