package com.photogram.servlet;

import com.photogram.dao.FollowDao;
import com.photogram.dao.PostDao;
import com.photogram.dao.UserDao;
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

@WebServlet(urlPatterns = {"/profile", "/profile/edit", "/profile/followers", "/profile/following"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class ProfileServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();
    private final PostDao postDao = new PostDao();
    private final FollowDao followDao = new FollowDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        User current = SessionUtil.getCurrentUser(req);

        if ("/profile/edit".equals(path)) {
            if (current == null) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            req.setAttribute("profileUser", current);
            req.getRequestDispatcher("/WEB-INF/jsp/profile-edit.jsp").forward(req, resp);
            return;
        }

        String username = req.getParameter("username");
        if (username == null || username.isBlank()) {
            if (current == null) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            username = current.getUsername();
        }

        try {
            Optional<User> profileOpt = userDao.findByUsername(username);
            if (profileOpt.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            User profile = profileOpt.get();
            Integer currentId = current != null ? current.getId() : null;

            if ("/profile/followers".equals(path)) {
                req.setAttribute("listTitle", "Подписчики");
                req.setAttribute("userList", userDao.findFollowers(profile.getId()));
            } else if ("/profile/following".equals(path)) {
                req.setAttribute("listTitle", "Подписки");
                req.setAttribute("userList", userDao.findFollowing(profile.getId()));
            }

            List<Post> posts = postDao.findByUserId(profile.getId(), currentId);
            boolean isOwn = current != null && current.getId() == profile.getId();
            boolean following = current != null && followDao.isFollowing(current.getId(), profile.getId());

            req.setAttribute("profileUser", profile);
            req.setAttribute("posts", posts);
            req.setAttribute("isOwnProfile", isOwn);
            req.setAttribute("isFollowing", following);

            if ("/profile/followers".equals(path) || "/profile/following".equals(path)) {
                req.getRequestDispatcher("/WEB-INF/jsp/user-list.jsp").forward(req, resp);
            } else {
                req.getRequestDispatcher("/WEB-INF/jsp/profile.jsp").forward(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/profile/edit".equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        User current = SessionUtil.getCurrentUser(req);
        if (current == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        String displayName = trim(req.getParameter("displayName"));
        String bio = trim(req.getParameter("bio"));

        try {
            String avatarPath = null;
            Part avatarPart = req.getPart("avatar");
            if (avatarPart != null && avatarPart.getSize() > 0) {
                avatarPath = FileUploadUtil.saveImage(avatarPart, getServletContext(), "avatars");
            }
            userDao.updateProfile(current.getId(), displayName, bio, avatarPath);
            User updated = userDao.findById(current.getId()).orElse(current);
            updated.setPasswordHash(null);
            SessionUtil.setCurrentUser(req, updated);
            resp.sendRedirect(req.getContextPath() + "/profile?username=" + updated.getUsername());
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("profileUser", current);
            req.getRequestDispatcher("/WEB-INF/jsp/profile-edit.jsp").forward(req, resp);
        }
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
