<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>结算</title>
    <style>
        body { font-family: "Microsoft YaHei", Arial; margin: 24px 30px; }
        .topbar { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #2d6cdf; padding-bottom: 10px; }
        .nav a { margin-right: 14px; color: #2d6cdf; text-decoration: none; }
        .user { color: #555; font-size: 14px; }
        table { border-collapse: collapse; width: 100%; margin-top: 16px; }
        th, td { border: 1px solid #ccd4e0; padding: 8px 10px; text-align: left; font-size: 14px; }
        th { background: #2d6cdf; color: #fff; }
        tr:nth-child(even) td { background: #f6f8fc; }
        .money { text-align: right; }
        .ok { color: #0a7d32; margin: 12px 0; }
        .err { border-left: 4px solid #d9534f; background: #fdf5f5; color: #b52b27; padding: 10px 14px; margin: 12px 0; }
        .btn { border: 1px solid #0a7d32; background: #fff; color: #0a7d32; padding: 3px 10px; border-radius: 3px; cursor: pointer; font-size: 13px; }
        .btn:disabled { border-color: #ccc; color: #aaa; cursor: not-allowed; }
        .note { color: #666; font-size: 13px; }
    </style>
</head>
<body>
<div class="topbar">
    <h2 style="margin:0;font-size:20px">陪玩师结算</h2>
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

<c:if test="${param.msg == 'settled'}">
    <p class="ok">结算完成：本次应付金额 <fmt:formatNumber value="${param.amount}" pattern="#,##0.00"/> 元（陪玩师 id = ${param.pid}），对应订单已标记为已结算。</p>
</c:if>
<c:if test="${not empty error}">
    <div class="err">${error}</div>
</c:if>

<p class="note">口径：只统计状态为「已完成」的订单；金额 = 订单总金额之和；已结算过的订单不会重复计入，所以同一陪玩师第二次点结算会提示没有待结算订单。</p>

<table>
    <thead>
    <tr>
        <th>陪玩师</th><th>擅长游戏</th><th>完成单数</th><th>总时长</th>
        <th>已完成金额(元)</th><th>待结算(元)</th><th>已结算(元)</th><th>平均评分</th><th>操作</th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="r" items="${rows}">
        <tr>
            <td><c:out value="${r.nickname}"/></td>
            <td><c:out value="${r.gameName}"/></td>
            <td>${r.doneCount}</td>
            <td>${r.totalHours} 小时</td>
            <td class="money"><fmt:formatNumber value="${r.totalMoney}" pattern="#,##0.00"/></td>
            <td class="money"><fmt:formatNumber value="${r.pendingMoney}" pattern="#,##0.00"/></td>
            <td class="money"><fmt:formatNumber value="${r.settledMoney}" pattern="#,##0.00"/></td>
            <td>
                <c:choose>
                    <c:when test="${empty r.avgScore}"><span style="color:#999">暂无评价</span></c:when>
                    <c:otherwise><fmt:formatNumber value="${r.avgScore}" pattern="0.0"/> 分</c:otherwise>
                </c:choose>
            </td>
            <td>
                <form method="post" action="${pageContext.request.contextPath}/settlement">
                    <input type="hidden" name="playmateId" value="${r.playmateId}"/>
                    <button class="btn" type="submit" ${r.settledAll ? 'disabled' : ''}>
                        ${r.settledAll ? '已结清' : '结算'}
                    </button>
                </form>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty rows}">
        <tr><td colspan="9" style="color:#999">还没有已完成的订单，暂无可结算数据</td></tr>
    </c:if>
    </tbody>
</table>
<p class="note">共 ${empty rows ? 0 : rows.size()} 位陪玩师有已完成订单</p>
</body>
</html>
