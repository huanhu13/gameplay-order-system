<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>新增陪玩师</title>
    <style>
        body { font-family: "Microsoft YaHei", Arial; margin: 24px 30px; }
        .form-row { margin: 12px 0; }
        label { display: inline-block; width: 90px; }
        input { padding: 6px; width: 260px; }
        .error { color: #c62828; background: #fdecea; padding: 8px 12px; border-left: 4px solid #c62828; }
        .user { color: #555; font-size: 14px; float: right; }
    </style>
</head>
<body>
<div class="user">
    当前用户：${sessionScope.loginUser.nickname}
    &nbsp;|&nbsp;<a href="${pageContext.request.contextPath}/logout">退出登录</a>
</div>
<h2>新增陪玩师</h2>

<c:if test="${not empty error}">
    <div class="error"><c:out value="${error}"/></div>
</c:if>

<form action="${pageContext.request.contextPath}/playmate/add" method="post">
    <div class="form-row">
        <label>昵称</label>
        <input type="text" name="nickname" value="<c:out value='${nickname}'/>" maxlength="50" required>
    </div>
    <div class="form-row">
        <label>擅长游戏</label>
        <input type="text" name="gameName" value="<c:out value='${gameName}'/>" maxlength="50" required>
    </div>
    <div class="form-row">
        <label>时薪(元)</label>
        <input type="text" name="price" value="<c:out value='${price}'/>" placeholder="1 ~ 999">
    </div>
    <div class="form-row">
        <button type="submit">保存</button>
        <a href="${pageContext.request.contextPath}/playmates">返回列表</a>
    </div>
</form>
</body>
</html>
