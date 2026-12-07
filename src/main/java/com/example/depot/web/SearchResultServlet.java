package com.example.depot.web;

import com.example.depot.dao.NeedDao;
import com.example.depot.model.Need;
import com.example.depot.model.User;
import com.example.depot.service.OfferMatchingService;
import com.example.depot.service.ScoredOffer;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/search-results")
public class SearchResultServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/search-results.jsp";

    @Inject NeedDao needDao;
    @Inject OfferMatchingService matchingService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        Long needId = parseId(req.getParameter("needId"));
        if (needId == null) {
            resp.sendRedirect(req.getContextPath() + "/seeker");
            return;
        }

        // A seeker can only see the results of his own needs
        Need need = needDao.findByIdAndUserId(needId, user.getId());
        if (need == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        List<ScoredOffer> results = matchingService.match(need);
        req.setAttribute("need", need);
        req.setAttribute("results", results);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    private static Long parseId(String s) {
        try {
            return (s == null || s.isBlank()) ? null : Long.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
