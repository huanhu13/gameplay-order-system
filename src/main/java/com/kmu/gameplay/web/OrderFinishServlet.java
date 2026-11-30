package com.kmu.gameplay.web;

import com.kmu.gameplay.exception.BusinessException;
import com.kmu.gameplay.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** 确认完成：POST /order/finish，把订单从「进行中」推进到「已完成」 */
@WebServlet("/order/finish")
public class OrderFinishServlet extends HttpServlet {

    private final OrderService service = new OrderService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String id = req.getParameter("id");
        try {
            service.finish(id);
            resp.sendRedirect(req.getContextPath() + "/orders?msg=finished&id=" + id);
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/message.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("确认完成失败：" + e.getMessage(), e);
        }
    }
}
