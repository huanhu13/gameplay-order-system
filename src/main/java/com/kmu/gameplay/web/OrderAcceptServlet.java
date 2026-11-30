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

/** 接单：POST /order/accept，把订单从「待接单」推进到「进行中」 */
@WebServlet("/order/accept")
public class OrderAcceptServlet extends HttpServlet {

    private final OrderService service = new OrderService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String id = req.getParameter("id");
        try {
            service.accept(id);
            resp.sendRedirect(req.getContextPath() + "/orders?msg=accepted&id=" + id);
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/message.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("接单失败：" + e.getMessage(), e);
        }
    }
}
