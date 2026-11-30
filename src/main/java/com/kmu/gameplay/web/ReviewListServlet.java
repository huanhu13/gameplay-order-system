package com.kmu.gameplay.web;

import com.kmu.gameplay.entity.Review;
import com.kmu.gameplay.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** 评价列表：GET /reviews */
@WebServlet("/reviews")
public class ReviewListServlet extends HttpServlet {

    private final OrderService service = new OrderService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Review> list = service.listReviews();
            req.setAttribute("reviews", list);
            req.getRequestDispatcher("/WEB-INF/views/review_list.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询评价失败：" + e.getMessage(), e);
        }
    }
}
