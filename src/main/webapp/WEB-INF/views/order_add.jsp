<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>新增订单</title>
    <style>
        body { font-family: "Microsoft YaHei", Arial; margin: 24px 30px; }
        .form-row { margin: 14px 0; }
        label { display: inline-block; width: 96px; }
        input, select { padding: 6px; width: 280px; }
        .error { color: #c62828; background: #fdecea; padding: 8px 12px; border-left: 4px solid #c62828; margin-bottom: 8px; }
        .hint { color: #888; font-size: 12px; margin-left: 100px; }
    </style>
</head>
<body>
<h2>新增订单</h2>

<c:if test="${not empty error}">
    <div class="error"><c:out value="${error}"/></div>
</c:if>

<form action="${pageContext.request.contextPath}/order/add" method="post">
    <div class="form-row">
        <label>陪玩师</label>
        <select name="playmateId" required>
            <option value="">-- 请选择 --</option>
            <c:forEach var="p" items="${playmateList}">
                <option value="${p.id}" ${p.id == selectedPlaymate ? 'selected' : ''}>
                    ${p.nickname}（${p.gameName} / ${p.price} 元时）
                </option>
            </c:forEach>
        </select>
    </div>
    <div class="form-row">
        <label>下单人</label>
        <input type="text" name="customerName" value="<c:out value='${customerName}'/>" maxlength="50" required>
    </div>
    <div class="form-row">
        <label>预约时间</label>
        <input type="datetime-local" name="appointTime" value="<c:out value='${appointTime}'/>" required>
        <div class="hint">必须晚于当前时间，且不超过 30 天</div>
    </div>
    <div class="form-row">
        <label>陪玩时长</label>
        <input type="number" name="hours" min="1" max="8" value="<c:out value='${hours}'/>" placeholder="1 ~ 8 小时" required>
        <div class="hint">总金额 = 陪玩师时薪 × 时长，由服务端计算</div>
    </div>
    <div class="form-row">
        <button type="submit">提交订单</button>
        <a href="${pageContext.request.contextPath}/orders">返回订单列表</a>
    </div>
</form>
</body>
</html>
