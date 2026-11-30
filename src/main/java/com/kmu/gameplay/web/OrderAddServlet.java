package com.kmu.gameplay.web;

import com.kmu.gameplay.exception.BusinessException;
import com.kmu.gameplay.service.OrderService;
import com.kmu.gameplay.service.PlaymateService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** 新增订单：GET 显示表单（带陪玩师下拉），POST 保存 */
@WebServlet("/order/add")
public class OrderAddServlet extends HttpServlet {

    private final OrderService orderService = new OrderService();
    private final PlaymateService playmateService = new PlaymateService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("playmateList", playmateService.listAll());
            req.getRequestDispatcher("/WEB-INF/views/order_add.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("加载陪玩师下拉失败：" + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int id = orderService.create(req.getParameter("playmateId"),
                    req.getParameter("customerName"),
                    req.getParameter("appointTime"),
                    req.getParameter("hours"));
            resp.sendRedirect(req.getContextPath() + "/orders?msg=ok&id=" + id);
        } catch (BusinessException e) {
            // 校验失败：回填用户输入 + 错误信息，不跳页，避免用户重填
            try {
                req.setAttribute("playmateList", playmateService.listAll());
            } catch (SQLException ignore) {
                // 下拉加载失败不影响错误提示
            }
            req.setAttribute("error", e.getMessage());
            req.setAttribute("customerName", req.getParameter("customerName"));
            req.setAttribute("appointTime", req.getParameter("appointTime"));
            req.setAttribute("hours", req.getParameter("hours"));
            req.setAttribute("selectedPlaymate", req.getParameter("playmateId"));
            req.getRequestDispatcher("/WEB-INF/views/order_add.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("保存订单失败：" + e.getMessage(), e);
        }
    }
}
