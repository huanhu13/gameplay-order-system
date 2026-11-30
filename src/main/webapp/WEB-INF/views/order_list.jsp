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
        th, td { border: 1px solid #ccd4e0; padding: 8px 10px; text-align: left; font-size: 14px; }
        th { background: #2d6cdf; color: #fff; }
        tr:nth-child(even) td { background: #f6f8fc; }
        .ok { color: #0a7d32; margin: 10px 0; }
        .money { text-align: right; }
        .act form { display: inline; }
        .btn { border: 1px solid #2d6cdf; background: #fff; color: #2d6cdf; padding: 3px 9px; border-radius: 3px; cursor: pointer; font-size: 13px; }
        .btn:hover { background: #eaf1ff; }
        .stars { color: #e6a300; letter-spacing: 1px; }
        .wait { color: #b26a00; }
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
    <a href="${pageContext.request.contextPath}/reviews">评价管理</a>
    <a href="${pageContext.request.contextPath}/settlement">结算</a>
</div>

<c:if test="${param.msg == 'ok'}">
    <p class="ok">下单成功！订单 id = ${param.id}</p>
</c:if>
<c:if test="${param.msg == 'accepted'}">
    <p class="ok">接单成功，订单 ${param.id} 已进入「进行中」。</p>
</c:if>
<c:if test="${param.msg == 'finished'}">
    <p class="ok">订单 ${param.id} 已确认完成，可以评价了。</p>
</c:if>
<c:if test="${param.msg == 'reviewed'}">
    <p class="ok">评价已保存，感谢反馈。</p>
</c:if>

<p><a href="${pageContext.request.contextPath}/order/add">+ 新增订单</a></p>

<table>
    <thead>
    <tr>
        <th>ID</th><th>订单号</th><th>陪玩师</th><th>下单人</th><th>预约时间</th>
        <th>时长</th><th>总金额(元)</th><th>状态</th><th>评价</th><th>操作</th><th>创建时间</th>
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
                    <c:when test="${o.status == 1}"><span style="color:#2d6cdf">${o.statusText}</span></c:when>
                    <c:when test="${o.status == 3}"><span style="color:#999">${o.statusText}</span></c:when>
                    <c:otherwise><span class="wait">${o.statusText}</span></c:otherwise>
                </c:choose>
            </td>
            <td>
                <c:choose>
                    <c:when test="${o.reviewed}">
                        <span class="stars">
                            <c:forEach begin="1" end="5" var="i">
                                <c:choose><c:when test="${i <= o.reviewScore}">★</c:when><c:otherwise>☆</c:otherwise></c:choose>
                            </c:forEach>
                        </span>
                    </c:when>
                    <c:otherwise><span style="color:#999">未评价</span></c:otherwise>
                </c:choose>
            </td>
            <td class="act">
                <c:choose>
                    <c:when test="${o.status == 0}">
                        <form method="post" action="${pageContext.request.contextPath}/order/accept">
                            <input type="hidden" name="id" value="${o.id}"/>
                            <button class="btn" type="submit">接单</button>
                        </form>
                    </c:when>
                    <c:when test="${o.status == 1}">
                        <form method="post" action="${pageContext.request.contextPath}/order/finish">
                            <input type="hidden" name="id" value="${o.id}"/>
                            <button class="btn" type="submit">确认完成</button>
                        </form>
                    </c:when>
                    <c:when test="${o.status == 2 && !o.reviewed}">
                        <a class="btn" style="text-decoration:none"
                           href="${pageContext.request.contextPath}/review/add?orderId=${o.id}">评价</a>
                    </c:when>
                    <c:otherwise><span style="color:#bbb">—</span></c:otherwise>
                </c:choose>
            </td>
            <td><fmt:formatDate value="${o.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty orders}">
        <tr><td colspan="11" style="color:#999">暂无订单</td></tr>
    </c:if>
    </tbody>
</table>
<p>共 ${empty orders ? 0 : orders.size()} 笔订单</p>
</body>
</html>
