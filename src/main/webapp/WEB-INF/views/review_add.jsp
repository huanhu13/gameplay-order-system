<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>订单评价</title>
    <style>
        body { font-family: "Microsoft YaHei", Arial; margin: 24px 30px; }
        h2 { font-size: 20px; margin: 0 0 14px; }
        .card { border: 1px solid #ccd4e0; border-radius: 4px; padding: 14px 18px; max-width: 640px; background: #fafbfe; }
        .card td { padding: 4px 10px 4px 0; font-size: 14px; }
        .err { border-left: 4px solid #d9534f; background: #fdf5f5; color: #b52b27; padding: 10px 14px; margin: 12px 0; max-width: 620px; }
        label { font-size: 14px; }
        textarea { width: 100%; max-width: 560px; height: 76px; font-family: inherit; font-size: 14px; padding: 6px; }
        .score { font-size: 18px; letter-spacing: 4px; }
        .btn { background: #2d6cdf; border: none; color: #fff; padding: 7px 20px; border-radius: 3px; cursor: pointer; }
        a { color: #2d6cdf; }
    </style>
</head>
<body>
<h2>评价订单</h2>

<c:if test="${not empty error}">
    <div class="err">${error}</div>
</c:if>

<c:if test="${not empty order}">
    <div class="card">
        <table>
            <tr><td>订单号</td><td>${order.orderNo}</td></tr>
            <tr><td>陪玩师</td><td><c:out value="${order.playmateNickname}"/></td></tr>
            <tr><td>预约时间</td><td><fmt:formatDate value="${order.appointTime}" pattern="yyyy-MM-dd HH:mm"/></td></tr>
            <tr><td>时长 / 金额</td><td>${order.hours} 小时 / <fmt:formatNumber value="${order.totalMoney}" pattern="#,##0.00"/> 元</td></tr>
            <tr><td>当前状态</td><td>${order.statusText}</td></tr>
        </table>
    </div>

    <form method="post" action="${pageContext.request.contextPath}/review/add" style="margin-top:16px">
        <input type="hidden" name="orderId" value="${order.id}"/>
        <p>
            <label>评分：</label>
            <span class="score">
                <label><input type="radio" name="score" value="5" checked/> ★★★★★</label>
                <label><input type="radio" name="score" value="4"/> ★★★★☆</label>
                <label><input type="radio" name="score" value="3"/> ★★★☆☆</label>
                <label><input type="radio" name="score" value="2"/> ★★☆☆☆</label>
                <label><input type="radio" name="score" value="1"/> ★☆☆☆☆</label>
            </span>
        </p>
        <p><label for="content">评价内容（不超过 200 字）：</label></p>
        <p><textarea id="content" name="content" placeholder="配合度、沟通、技术，写两句就行"></textarea></p>
        <p><button class="btn" type="submit">提交评价</button>
            &nbsp;<a href="${pageContext.request.contextPath}/orders">返回订单列表</a></p>
    </form>
</c:if>
</body>
</html>
