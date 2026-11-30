<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>操作未完成</title>
    <style>
        body { font-family: "Microsoft YaHei", Arial; margin: 40px 60px; }
        .box { border-left: 4px solid #d9534f; background: #fdf5f5; padding: 16px 20px; }
        a { color: #2d6cdf; }
    </style>
</head>
<body>
<div class="box">
    <h3 style="margin-top:0">操作未完成</h3>
    <p style="color:#b52b27">${error}</p>
</div>
<p><a href="${pageContext.request.contextPath}/orders">返回订单列表</a>
   &nbsp;|&nbsp;<a href="${pageContext.request.contextPath}/settlement">前往结算</a></p>
</body>
</html>
