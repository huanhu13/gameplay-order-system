package com.kmu.gameplay.web;

import com.kmu.gameplay.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 实验七部署加固：健康检查接口。
 * 用途：部署后用 curl 一条命令确认“应用起来了 + 数据库连得上”，不用打开浏览器猜。
 * 返回：200 + 纯文本 "UP db=up"，数据库不可用时 503 + "DOWN db=down"。
 */
@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        boolean dbOk = false;
        try (Connection conn = DBUtil.getConnection()) {
            dbOk = conn.isValid(2);
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
        PrintWriter out = resp.getWriter();
        if (dbOk) {
            out.println("UP db=up time=" + ts);
        } else {
            out.println("DOWN db=down time=" + ts);
        }
    }
}
