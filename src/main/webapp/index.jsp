<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%-- 首页不做业务，直接进列表；未登录时会被 AuthFilter 拦到登录页 --%>
<% response.sendRedirect(request.getContextPath() + "/playmates"); %>
