package com.example.depot.web;

import com.example.depot.dao.NeedDao;
import com.example.depot.enums.SpaceType;
import com.example.depot.model.Need;
import com.example.depot.model.User;
import com.example.depot.util.ConstraintMessages;
import com.example.depot.util.CoordinateValidator;
import com.example.depot.util.RequestParams;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;

import java.io.IOException;
import java.util.List;

@WebServlet("/seeker")
public class SeekerServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/seeker.jsp";

    @Inject NeedDao needDao;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = (User) req.getSession().getAttribute("user");

        CoordinateValidator.Result location = CoordinateValidator.validate(
                req.getParameter("latitude"),
                req.getParameter("longitude"));
        if (!location.isValid()) {
            fail(req, resp, "locationError", location.getMessage());
            return;
        }

        // Conversion only (text -> number/date/enum). Business rules live in the Need entity.
        RequestParams in = new RequestParams(req);
        Need need = buildNeed(in, user, location);
        if (in.hasErrors()) {
            fail(req, resp, in.errors());
            return;
        }

        try {
            needDao.save(need);                  // runs Bean Validation before persisting
        } catch (ConstraintViolationException e) {
            fail(req, resp, ConstraintMessages.of(e));
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/search-results?needId=" + need.getId());
    }

    private Need buildNeed(RequestParams in, User user, CoordinateValidator.Result location) {
        Need need = new Need();
        need.setSeeker(user);
        need.setNeedTitle(in.text("title"));
        need.setNeedDescription(in.text("description"));
        need.setRequiredAreaSqm(in.decimal("requiredArea", "Required area"));
        need.setNeedLatitude(location.getLatitude());
        need.setNeedLongitude(location.getLongitude());
        need.setMaximumDistanceKm(in.decimal("maxDistanceKm", "Maximum distance"));
        need.setNeedSpaceType(in.enumValue("spaceType", SpaceType.class, "Space type"));
        need.setMaximumDailyBudget(in.decimal("maxDailyBudget", "Maximum daily budget"));
        need.setNeedStartDate(in.date("startDate", "Start date"));
        need.setNeedEndDate(in.date("endDate", "End date"));
        return need;
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp,
                      String attr, String message) throws ServletException, IOException {
        req.setAttribute(attr, message);
        forwardBadRequest(req, resp);
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp,
                      List<String> errors) throws ServletException, IOException {
        req.setAttribute("errors", errors);
        forwardBadRequest(req, resp);
    }

    private void forwardBadRequest(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}
