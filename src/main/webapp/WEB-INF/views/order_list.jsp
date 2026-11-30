<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>订单列表</title>
    <style>
        body { font-family: "Microsoft YaHei", Arial; margin: 24px 30px; }
        .topbar { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #2d6cdf; padding-bottom: 10px; }
        .nav a { margin-right: 14px; color: #2d6cdf; text-decoration: none; }
        .user { color: #555; font-size: 14px; }
        table { border-collapse: collapse; width: 100%; margin-top: 16px; }
        th, td { border: 1px solid #ccd4e0; padding: 8px 10px; text-align: left; }
        th { background: #2d6cdf; color: #fff; }
        tr:nth-child(even) td { background: #f6f8fc; }
        .ok { color: #0a7d32; margin: 10px 0; }
        .money { text-align: right; }
    </style>
</head>
<body>
<div class="topbar">
    <h2 style="margin:0;font-size:20px">订单管理</h2>
    <div class="user">
        当前用户：${sessionScope.loginUser.nickname}
        &nbsp;|&nbsp;<a href="${pageContext.request.contextPath}/logout">退出登录</a>
    </div>
</div>

<div class="nav" style="margin-top:12px">
    <a href="${pageContext.request.contextPath}/playmates">陪玩师管理</a>
    <a href="${pageContext.request.contextPath}/orders">订单管理</a>
</div>

<c:if test="${param.msg == 'ok'}">
    <p class="ok">下单成功！订单 id = ${param.id}</p>
</c:if>

<p><a href="${pageContext.request.contextPath}/order/add">+ 新增订单</a></p>

<table>
    <thead>
    <tr>
        <th>ID</th><th>订单号</th><th>陪玩师</th><th>下单人</th><th>预约时间</th>
        <th>时长</th><th>总金额(元)</th><th>状态</th><th>创建时间</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="o" items="${orders}">
        <tr>
            <td>${o.id}</td>
            <td>${o.orderNo}</td>
            <td><c:out value="${o.playmateNickname}"/></td>
            <td><c:out value="${o.customerName}"/></td>
            <td><fmt:formatDate value="${o.appointTime}" pattern="yyyy-MM-dd HH:mm"/></td>
            <td>${o.hours} 小时</td>
            <td class="money"><fmt:formatNumber value="${o.totalMoney}" pattern="#,##0.00"/></td>
            <td>
                <c:choose>
                    <c:when test="${o.status == 2}"><span style="color:#0a7d32">${o.statusText}</span></c:when>
                    <c:when test="${o.status == 3}"><span style="color:#999">${o.statusText}</span></c:when>
                    <c:otherwise><span style="color:#b26a00">${o.statusText}</span></c:otherwise>
                </c:choose>
            </td>
            <td><fmt:formatDate value="${o.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty orders}">
        <tr><td colspan="9" style="color:#999">暂无订单</td></tr>
    </c:if>
    </tbody>
</table>
<p>共 ${empty orders ? 0 : orders.size()} 笔订单</p>
</body>
</html>
