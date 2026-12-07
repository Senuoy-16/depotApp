
package com.example.depot.filter;

import com.example.depot.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse resp = (HttpServletResponse) rs;

        String path = req.getServletPath();

        HttpSession session = req.getSession(false);
        User u = (session == null) ? null : (User) session.getAttribute("user");

        if (
           path.startsWith("/css/") ||
           path.startsWith("/js/") ||
           path.startsWith("/images/")
        ) {
            chain.doFilter(rq, rs);
            return;
        }

        if (u != null) {
            if ("/login".equals(path) || "/register".equals(path)) {
                if (u.is_offer()) {
                    resp.sendRedirect(req.getContextPath() + "/offer");
                } else if (u.is_seeker()) {
                    resp.sendRedirect(req.getContextPath() + "/seeker");
                }
                return;
            }

            if (
               "/offer".equals(path) && !u.is_offer() ||
               "/seeker".equals(path) && !u.is_seeker()
            ) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        } else {
            // Allow unauthenticated users to access login/register
            if ("/login".equals(path) || "/register".equals(path)) {
                chain.doFilter(rq, rs);
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        chain.doFilter(rq, rs);
    }
}
