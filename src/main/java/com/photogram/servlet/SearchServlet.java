package com.photogram.servlet;

import com.photogram.dao.PostDao;
import com.photogram.dao.UserDao;
import com.photogram.model.Post;
import com.photogram.model.User;
import com.photogram.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

@WebServlet("/search")
public class SearchServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();
    private final PostDao postDao = new PostDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = trim(req.getParameter("q"));
        User current = SessionUtil.getCurrentUser(req);
        Integer currentId = current != null ? current.getId() : null;

        List<User> users = Collections.emptyList();
        List<Post> posts = Collections.emptyList();

        if (q != null && q.length() >= 2) {
            try {
                users = userDao.search(q, 20);
                posts = postDao.search(q, currentId, 20);
            } catch (SQLException e) {
                throw new ServletException(e);
            }
        }

        req.setAttribute("query", q);
        req.setAttribute("users", users);
        req.setAttribute("posts", posts);
        req.getRequestDispatcher("/WEB-INF/jsp/search.jsp").forward(req, resp);
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }
}
