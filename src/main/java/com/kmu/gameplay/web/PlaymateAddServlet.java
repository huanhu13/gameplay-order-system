package com.kmu.gameplay.web;

import com.kmu.gameplay.exception.BusinessException;
import com.kmu.gameplay.service.PlaymateService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** 新增陪玩师（受 AuthFilter 保护） */
@WebServlet("/playmate/add")
public class PlaymateAddServlet extends HttpServlet {

    private final PlaymateService service = new PlaymateService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/add.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            int id = service.create(req.getParameter("nickname"),
                    req.getParameter("gameName"),
                    req.getParameter("price"));
            resp.sendRedirect(req.getContextPath() + "/playmates?msg=ok&id=" + id);
        } catch (BusinessException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("nickname", req.getParameter("nickname"));
            req.setAttribute("gameName", req.getParameter("gameName"));
            req.setAttribute("price", req.getParameter("price"));
            req.getRequestDispatcher("/WEB-INF/views/add.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("保存陪玩师失败：" + e.getMessage(), e);
        }
    }
}
