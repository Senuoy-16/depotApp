package com.example.depot.web;

import com.example.depot.dao.OfferDao;
import com.example.depot.enums.SpaceType;
import com.example.depot.model.Offer;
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

@WebServlet("/offer")
public class OfferServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/offer.jsp";

    @Inject OfferDao offerDao;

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

        // Conversion only (text -> number/date/enum). Business rules live in the Offer entity.
        RequestParams in = new RequestParams(req);
        Offer offer = buildOffer(in, user, location);
        if (in.hasErrors()) {
            fail(req, resp, in.errors());
            return;
        }

        try {
            offerDao.save(offer);                // runs Bean Validation before persisting
        } catch (ConstraintViolationException e) {
            fail(req, resp, ConstraintMessages.of(e));
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/offer");
    }

    private Offer buildOffer(RequestParams in, User user, CoordinateValidator.Result location) {
        Offer offer = new Offer();
        offer.setOwner(user);
        offer.setOfferTitle(in.text("title"));
        offer.setOfferDescription(in.text("description"));
        offer.setAvailableAreaSqm(in.decimal("area", "Available area"));
        offer.setOfferLatitude(location.getLatitude());
        offer.setOfferLongitude(location.getLongitude());
        offer.setOfferSpaceType(in.enumValue("spaceType", SpaceType.class, "Space type"));
        offer.setOfferDailyPrice(in.decimal("dailyPrice", "Daily price"));
        offer.setOfferStartDate(in.date("startDate", "Start date"));
        offer.setOfferEndDate(in.date("endDate", "End date"));
        return offer;
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp,
                      String attr, String message) throws ServletException, IOException {
        req.setAttribute(attr, message);
        forward(req, resp);
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp,
                      List<String> errors) throws ServletException, IOException {
        req.setAttribute("errors", errors);
        forward(req, resp);
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }
}
