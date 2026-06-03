package com.photogram.servlet;

import com.photogram.dao.UserDao;
import com.photogram.model.User;
import com.photogram.util.PasswordUtil;
import com.photogram.util.SessionUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (SessionUtil.isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/feed");
            return;
        }
        if ("1".equals(req.getParameter("registered"))) {
            req.setAttribute("message", "Регистрация успешна. Войдите в аккаунт.");
        }
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String login = trim(req.getParameter("login"));
        String password = req.getParameter("password");

        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("error", "Введите логин и пароль");
            req.setAttribute("login", login);
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
            return;
        }

        try {
            Optional<User> userOpt = userDao.findByLogin(login);
            if (userOpt.isEmpty() || !PasswordUtil.verify(password, userOpt.get().getPasswordHash())) {
                req.setAttribute("error", "Неверный логин или пароль");
                req.setAttribute("login", login);
                req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
                return;
            }
            User user = userOpt.get();
            user.setPasswordHash(null);
            SessionUtil.setCurrentUser(req, user);
            resp.sendRedirect(req.getContextPath() + "/feed");
        } catch (SQLException e) {
            req.setAttribute("error", "Ошибка базы данных");
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
        }
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }
}
