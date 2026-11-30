package com.kmu.gameplay.web;

import com.kmu.gameplay.entity.Order;
import com.kmu.gameplay.exception.BusinessException;
import com.kmu.gameplay.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** 评价：GET /review/add?orderId=n 出表单，POST 提交。只能评已完成的订单，且一单一次 */
@WebServlet("/review/add")
public class ReviewAddServlet extends HttpServlet {

    private final OrderService service = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String orderId = req.getParameter("orderId");
        try {
            Order o = service.find(orderId);
            if (o == null) {
                req.setAttribute("error", "订单不存在");
                req.getRequestDispatcher("/WEB-INF/views/message.jsp").forward(req, resp);
                return;
            }
            req.setAttribute("order", o);
            req.getRequestDispatcher("/WEB-INF/views/review_add.jsp").forward(req, resp);
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/message.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("加载订单失败：" + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String orderId = req.getParameter("orderId");
        String score = req.getParameter("score");
        String content = req.getParameter("content");
        try {
            service.createReview(orderId, score, content);
            resp.sendRedirect(req.getContextPath() + "/orders?msg=reviewed&id=" + orderId);
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("order", safeFind(orderId));
            req.getRequestDispatcher("/WEB-INF/views/review_add.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("保存评价失败：" + e.getMessage(), e);
        }
    }

    private Order safeFind(String orderId) {
        try {
            return service.find(orderId);
        } catch (Exception ignore) {
            return null;
        }
    }
}
