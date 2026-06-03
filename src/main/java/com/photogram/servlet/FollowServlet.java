package com.photogram.servlet;

import com.photogram.dao.FollowDao;
import com.photogram.model.User;
import com.photogram.util.SessionUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/follow")
public class FollowServlet extends HttpServlet {
    private final FollowDao followDao = new FollowDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User current = SessionUtil.getCurrentUser(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int userId = parseInt(req.getParameter("userId"), 0);
        String action = req.getParameter("action");
        String username = req.getParameter("username");
        String redirect = req.getContextPath() + "/profile?username=" + (username != null ? username : "");

        try {
            if ("unfollow".equals(action)) {
                followDao.unfollow(current.getId(), userId);
            } else {
                followDao.follow(current.getId(), userId);
            }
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
