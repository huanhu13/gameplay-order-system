package com.kmu.gameplay.web;

import com.kmu.gameplay.entity.Order;
import com.kmu.gameplay.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** 订单列表：GET /orders（受登录过滤器保护） */
@WebServlet("/orders")
public class OrderListServlet extends HttpServlet {

    private final OrderService service = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Order> list = service.listAll();
            req.setAttribute("orders", list);
            req.getRequestDispatcher("/WEB-INF/views/order_list.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询订单列表失败：" + e.getMessage(), e);
        }
    }
}
