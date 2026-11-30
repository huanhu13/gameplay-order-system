package com.kmu.gameplay.web;

import com.kmu.gameplay.entity.SettlementRow;
import com.kmu.gameplay.exception.BusinessException;
import com.kmu.gameplay.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/** 结算：GET /settlement 看汇总，POST /settlement（playmateId）执行结算 */
@WebServlet("/settlement")
public class SettlementServlet extends HttpServlet {

    private final OrderService service = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<SettlementRow> rows = service.settlementRows();
            req.setAttribute("rows", rows);
            req.getRequestDispatcher("/WEB-INF/views/settlement.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询结算汇总失败：" + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String playmateId = req.getParameter("playmateId");
        try {
            BigDecimal amount = service.settle(playmateId);
            resp.sendRedirect(req.getContextPath() + "/settlement?msg=settled&amount=" + amount.toPlainString()
                    + "&pid=" + playmateId);
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            try {
                req.setAttribute("rows", service.settlementRows());
            } catch (SQLException ignore) { }
            req.getRequestDispatcher("/WEB-INF/views/settlement.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("结算失败：" + e.getMessage(), e);
        }
    }
}
