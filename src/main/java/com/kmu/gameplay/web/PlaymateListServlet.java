package com.kmu.gameplay.web;

import com.kmu.gameplay.entity.Playmate;
import com.kmu.gameplay.service.PlaymateService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** 列表查询（受 AuthFilter 保护）：GET /playmates */
@WebServlet("/playmates")
public class PlaymateListServlet extends HttpServlet {

    private final PlaymateService service = new PlaymateService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Playmate> list = service.listAll();
            req.setAttribute("playmates", list);
            req.getRequestDispatcher("/WEB-INF/views/list.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询陪玩师列表失败：" + e.getMessage(), e);
        }
    }
}
