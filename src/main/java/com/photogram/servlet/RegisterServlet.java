package com.photogram.servlet;

import com.photogram.dao.UserDao;
import com.photogram.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = trim(req.getParameter("username"));
        String email = trim(req.getParameter("email"));
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");

        if (username == null || username.length() < 3) {
            req.setAttribute("error", "Логин должен быть не короче 3 символов");
            forwardWithInput(req, resp, username, email);
            return;
        }
        if (email == null || !email.contains("@")) {
            req.setAttribute("error", "Введите корректный email");
            forwardWithInput(req, resp, username, email);
            return;
        }
        if (password == null || password.length() < 6) {
            req.setAttribute("error", "Пароль должен быть не короче 6 символов");
            forwardWithInput(req, resp, username, email);
            return;
        }
        if (!password.equals(confirm)) {
            req.setAttribute("error", "Пароли не совпадают");
            forwardWithInput(req, resp, username, email);
            return;
        }

        try {
            if (userDao.existsByUsernameOrEmail(username, email)) {
                req.setAttribute("error", "Логин или email уже заняты");
                forwardWithInput(req, resp, username, email);
                return;
            }
            userDao.create(username, email, PasswordUtil.hash(password));
            resp.sendRedirect(req.getContextPath() + "/login?registered=1");
        } catch (SQLException e) {
            req.setAttribute("error", "Ошибка базы данных. Проверьте подключение PostgreSQL.");
            forwardWithInput(req, resp, username, email);
        }
    }

    private void forwardWithInput(HttpServletRequest req, HttpServletResponse resp, String username, String email)
            throws ServletException, IOException {
        req.setAttribute("username", username);
        req.setAttribute("email", email);
        req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }
}
