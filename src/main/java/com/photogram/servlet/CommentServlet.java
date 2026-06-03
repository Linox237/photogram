package com.photogram.servlet;

import com.photogram.dao.CommentDao;
import com.photogram.model.User;
import com.photogram.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/comment")
public class CommentServlet extends HttpServlet {
    private final CommentDao commentDao = new CommentDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User current = SessionUtil.getCurrentUser(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        int postId = parseInt(req.getParameter("postId"), 0);
        String redirect = req.getContextPath() + "/post?id=" + postId;

        try {
            if ("add".equals(action)) {
                String text = trim(req.getParameter("text"));
                if (!text.isBlank()) {
                    commentDao.add(postId, current.getId(), text);
                }
            } else if ("update".equals(action)) {
                int commentId = parseInt(req.getParameter("commentId"), 0);
                String text = trim(req.getParameter("text"));
                commentDao.update(commentId, current.getId(), text);
            } else if ("delete".equals(action)) {
                int commentId = parseInt(req.getParameter("commentId"), 0);
                commentDao.delete(commentId, current.getId());
            }
        } catch (SQLException e) {
            throw new ServletException(e);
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

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
