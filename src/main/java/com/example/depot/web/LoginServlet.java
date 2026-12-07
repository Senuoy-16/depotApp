package com.example.depot.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import jakarta.inject.Inject;

import com.example.depot.service.AuthService;


@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Inject
    AuthService auth;

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        var user = auth.authenticate(req.getParameter("email"), req.getParameter("password"));
        if (user == null) {
            req.setAttribute("error", "Invalid email or password");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }
        req.changeSessionId();                           // prevents session fixation
        HttpSession s = req.getSession(true);
        s.setAttribute("user", user);
        resp.sendRedirect(req.getContextPath() + (user.is_offer() ? "/offer" : "/seeker"));
    }
}