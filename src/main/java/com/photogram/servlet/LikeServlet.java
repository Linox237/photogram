package com.photogram.servlet;

import com.photogram.dao.LikeDao;
import com.photogram.model.User;
import com.photogram.util.SessionUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/like")
public class LikeServlet extends HttpServlet {
    private final LikeDao likeDao = new LikeDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User current = SessionUtil.getCurrentUser(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int postId = parseInt(req.getParameter("postId"), 0);
        String redirect = req.getParameter("redirect");
        if (redirect == null || redirect.isBlank()) {
            redirect = req.getContextPath() + "/feed";
        }

        try {
            likeDao.toggle(current.getId(), postId);
        } catch (SQLException ignored) {
        }
        resp.sendRedirect(redirect);
    }

    private int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return def;
        }
    }
}
