<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>陪玩师列表</title>
    <style>
        body { font-family: "Microsoft YaHei", Arial; margin: 24px 30px; }
        .topbar { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #2d6cdf; padding-bottom: 10px; }
        .topbar .user { color: #555; font-size: 14px; }
        table { border-collapse: collapse; width: 100%; margin-top: 16px; }
        th, td { border: 1px solid #ccd4e0; padding: 8px 10px; text-align: left; }
        th { background: #2d6cdf; color: #fff; }
        tr:nth-child(even) td { background: #f6f8fc; }
        .ok { color: #0a7d32; margin: 10px 0; }
        .empty { color: #999; padding: 14px; }
    </style>
</head>
<body>
<div class="topbar">
    <h2 style="margin:0;font-size:20px">游戏陪玩订单评价系统 —— 陪玩师列表</h2>
    <div class="user">
        当前用户：${sessionScope.loginUser.nickname}（${sessionScope.loginUser.roleText}）
        &nbsp;|&nbsp;<a href="${pageContext.request.contextPath}/logout">退出登录</a>
    </div>
</div>

<c:if test="${param.msg == 'ok'}">
    <p class="ok">新增成功！新记录的 id = ${param.id}</p>
</c:if>

<p><a href="${pageContext.request.contextPath}/playmate/add">+ 新增陪玩师</a></p>

<table>
    <thead>
    <tr>
        <th>ID</th><th>昵称</th><th>擅长游戏</th><th>时薪(元)</th><th>状态</th><th>创建时间</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="p" items="${playmates}" varStatus="st">
        <tr>
            <td>${p.id}</td>
            <td><c:out value="${p.nickname}"/></td>
            <td><c:out value="${p.gameName}"/></td>
            <td><fmt:formatNumber value="${p.price}" pattern="#,##0.00"/></td>
            <td>
                <c:choose>
                    <c:when test="${p.status == 1}"><span style="color:#0a7d32">${p.statusText}</span></c:when>
                    <c:when test="${p.status == 2}"><span style="color:#c62828">${p.statusText}</span></c:when>
                    <c:otherwise><span style="color:#b26a00">${p.statusText}</span></c:otherwise>
                </c:choose>
            </td>
            <td><fmt:formatDate value="${p.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty playmates}">
        <tr><td colspan="6" class="empty">暂无数据</td></tr>
    </c:if>
    </tbody>
</table>
<p>共 ${empty playmates ? 0 : playmates.size()} 条记录</p>
</body>
</html>
