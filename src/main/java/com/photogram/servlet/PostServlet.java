package com.photogram.servlet;

import com.photogram.dao.CommentDao;
import com.photogram.dao.PostDao;
import com.photogram.model.Comment;
import com.photogram.model.Post;
import com.photogram.model.User;
import com.photogram.util.FileUploadUtil;
import com.photogram.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@WebServlet(urlPatterns = {"/post", "/post/new", "/post/edit"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class PostServlet extends HttpServlet {
    private final PostDao postDao = new PostDao();
    private final CommentDao commentDao = new CommentDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        User current = SessionUtil.getCurrentUser(req);

        if ("/post/new".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/jsp/post-new.jsp").forward(req, resp);
            return;
        }

        if ("/post/edit".equals(path)) {
            if (current == null) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            int postId = parseInt(req.getParameter("id"), 0);
            try {
                Optional<Post> post = postDao.findById(postId, current.getId());
                if (post.isEmpty() || post.get().getUserId() != current.getId()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("post", post.get());
                req.getRequestDispatcher("/WEB-INF/jsp/post-edit.jsp").forward(req, resp);
            } catch (SQLException e) {
                throw new ServletException(e);
            }
            return;
        }

        int postId = parseInt(req.getParameter("id"), 0);
        if (postId <= 0) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            Integer currentId = current != null ? current.getId() : null;
            Optional<Post> postOpt = postDao.findById(postId, currentId);
            if (postOpt.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            List<Comment> comments = commentDao.findByPostId(postId);
            req.setAttribute("post", postOpt.get());
            req.setAttribute("comments", comments);
            req.setAttribute("isOwner", current != null && current.getId() == postOpt.get().getUserId());
            req.getRequestDispatcher("/WEB-INF/jsp/post.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User current = SessionUtil.getCurrentUser(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        try {
            if ("delete".equals(action)) {
                int postId = parseInt(req.getParameter("id"), 0);
                postDao.delete(postId, current.getId());
                resp.sendRedirect(req.getContextPath() + "/profile?username=" + current.getUsername());
                return;
            }

            if ("update".equals(action)) {
                int postId = parseInt(req.getParameter("id"), 0);
                String caption = trim(req.getParameter("caption"));
                if (postDao.belongsToUser(postId, current.getId())) {
                    postDao.updateCaption(postId, current.getId(), caption);
                }
                resp.sendRedirect(req.getContextPath() + "/post?id=" + postId);
                return;
            }

            Part imagePart = req.getPart("image");
            String caption = trim(req.getParameter("caption"));
            String imagePath = FileUploadUtil.saveImage(imagePart, getServletContext(), "posts");
            if (imagePath == null) {
                req.setAttribute("error", "Выберите изображение (JPEG или PNG)");
                req.getRequestDispatcher("/WEB-INF/jsp/post-new.jsp").forward(req, resp);
                return;
            }
            Post post = postDao.create(current.getId(), imagePath, caption);
            resp.sendRedirect(req.getContextPath() + "/post?id=" + post.getId());
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/post-new.jsp").forward(req, resp);
        }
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
