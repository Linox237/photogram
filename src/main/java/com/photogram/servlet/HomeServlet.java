package com.photogram.servlet;

import com.photogram.dao.PostDao;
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
import java.util.List;

@WebServlet("/feed")
public class HomeServlet extends HttpServlet {
    private static final int PAGE_SIZE = 5;
    private final PostDao postDao = new PostDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User current = SessionUtil.getCurrentUser(req);
        if (current == null) {
            req.getRequestDispatcher("/WEB-INF/jsp/welcome.jsp").forward(req, resp);
            return;
        }

        int page = parsePage(req.getParameter("page"));
        int offset = (page - 1) * PAGE_SIZE;

        try {
            List<Post> posts = postDao.findFeed(current.getId(), offset, PAGE_SIZE + 1);
            boolean hasMore = posts.size() > PAGE_SIZE;
            if (hasMore) {
                posts = posts.subList(0, PAGE_SIZE);
            }
            req.setAttribute("posts", posts);
            req.setAttribute("page", page);
            req.setAttribute("hasMore", hasMore);

            if ("1".equals(req.getParameter("partial"))) {
                req.getRequestDispatcher("/WEB-INF/jsp/feed-partial.jsp").forward(req, resp);
                return;
            }
            req.getRequestDispatcher("/WEB-INF/jsp/feed.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private int parsePage(String param) {
        if (param == null) {
            return 1;
        }
        try {
            return Math.max(1, Integer.parseInt(param));
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
