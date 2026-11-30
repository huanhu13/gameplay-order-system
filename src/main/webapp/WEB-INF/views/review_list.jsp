<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>评价管理</title>
    <style>
        body { font-family: "Microsoft YaHei", Arial; margin: 24px 30px; }
        .topbar { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #2d6cdf; padding-bottom: 10px; }
        .nav a { margin-right: 14px; color: #2d6cdf; text-decoration: none; }
        .user { color: #555; font-size: 14px; }
        table { border-collapse: collapse; width: 100%; margin-top: 16px; }
        th, td { border: 1px solid #ccd4e0; padding: 8px 10px; text-align: left; font-size: 14px; }
        th { background: #2d6cdf; color: #fff; }
        tr:nth-child(even) td { background: #f6f8fc; }
        .stars { color: #e6a300; letter-spacing: 1px; }
    </style>
</head>
<body>
<div class="topbar">
    <h2 style="margin:0;font-size:20px">评价管理</h2>
    <div class="user">
        当前用户：${sessionScope.loginUser.nickname}
        &nbsp;|&nbsp;<a href="${pageContext.request.contextPath}/logout">退出登录</a>
    </div>
</div>

<div class="nav" style="margin-top:12px">
    <a href="${pageContext.request.contextPath}/playmates">陪玩师管理</a>
    <a href="${pageContext.request.contextPath}/orders">订单管理</a>
    <a href="${pageContext.request.contextPath}/reviews">评价管理</a>
    <a href="${pageContext.request.contextPath}/settlement">结算</a>
</div>

<table>
    <thead>
    <tr><th>ID</th><th>订单号</th><th>陪玩师</th><th>评分</th><th>评价内容</th><th>评价时间</th></tr>
    </thead>
    <tbody>
    <c:forEach var="r" items="${reviews}">
        <tr>
            <td>${r.id}</td>
            <td>${r.orderNo}</td>
            <td><c:out value="${r.playmateNickname}"/></td>
            <td>
                <span class="stars">
                    <c:forEach begin="1" end="5" var="i">
                        <c:choose><c:when test="${i <= r.score}">★</c:when><c:otherwise>☆</c:otherwise></c:choose>
                    </c:forEach>
                </span>
            </td>
            <td><c:out value="${empty r.content ? '（未填写内容）' : r.content}"/></td>
            <td><fmt:formatDate value="${r.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty reviews}">
        <tr><td colspan="6" style="color:#999">还没有任何评价</td></tr>
    </c:if>
    </tbody>
</table>
<p>共 ${empty reviews ? 0 : reviews.size()} 条评价</p>
</body>
</html>
