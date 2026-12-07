<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.time.LocalDate, java.time.format.DateTimeFormatter" %>
<%@ page import="java.util.List, java.util.Locale" %>
<%@ page import="com.example.depot.model.Need" %>
<%@ page import="com.example.depot.model.Offer" %>
<%@ page import="com.example.depot.model.User" %>
<%@ page import="com.example.depot.service.ScoredOffer" %>
<%@ page import="com.example.depot.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    Need need = (Need) request.getAttribute("need");
    @SuppressWarnings("unchecked")
    List<ScoredOffer> results = (List<ScoredOffer>) request.getAttribute("results");
%>
<%!
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

    private static String f1(double v) { return String.format(Locale.US, "%.1f", v); }
    private static String f2(double v) { return String.format(Locale.US, "%.2f", v); }
    private static int pct(double v) { return (int) Math.round(v * 100); }
    private static String date(LocalDate d) { return d == null ? "" : d.format(DATE_FMT); }
    private static String type(Enum<?> e) { return e.name().replace('_', ' '); }

    /** 33.5731° N, 7.5898° W */
    private static String coords(double lat, double lon) {
        return String.format(Locale.US, "%.4f° %s, %.4f° %s",
                Math.abs(lat), lat >= 0 ? "N" : "S",
                Math.abs(lon), lon >= 0 ? "E" : "W");
    }

    private static String osmUrl(double lat, double lon) {
        return String.format(Locale.US,
                "https://www.openstreetmap.org/?mlat=%.6f&mlon=%.6f#map=15/%.6f/%.6f",
                lat, lon, lat, lon);
    }

    private static String osmRouteUrl(
            double startLat, double startLon,
            double endLat, double endLon) {

        return String.format(Locale.US,
            "https://www.openstreetmap.org/directions?engine=fossgis_osrm_car&route=%.6f%%2C%.6f%%3B%.6f%%2C%.6f",
            startLat, startLon, endLat, endLon);
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Matching offers</title>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap">
  <link rel="stylesheet" href="<%= ctx %>/css/forms.css?v=4">
</head>
<body>
  <%-- Icon sprite (inline, no extra dependency) --%>
  <svg width="0" height="0" style="position:absolute" aria-hidden="true" focusable="false">
    <symbol id="i-area" viewBox="0 0 24 24"><path d="M4 9V4h5M20 15v5h-5M4 4l6 6M20 20l-6-6"/></symbol>
    <symbol id="i-pin" viewBox="0 0 24 24"><path d="M12 21s7-6.2 7-11a7 7 0 10-14 0c0 4.8 7 11 7 11z"/><circle cx="12" cy="10" r="2.5"/></symbol>
    <symbol id="i-calendar" viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10h18M8 3v4M16 3v4"/></symbol>
    <symbol id="i-route" viewBox="0 0 24 24"><circle cx="6" cy="18" r="2"/><circle cx="18" cy="6" r="2"/><path d="M8 18h5a3 3 0 000-6h-2a3 3 0 010-6h5"/></symbol>
    <symbol id="i-box" viewBox="0 0 24 24"><path d="M3 8l9-5 9 5v8l-9 5-9-5V8z"/><path d="M3 8l9 5 9-5M12 13v8"/></symbol>
    <symbol id="i-user" viewBox="0 0 24 24"><circle cx="12" cy="8" r="4"/><path d="M4 21c0-4.4 3.6-7 8-7s8 2.6 8 7"/></symbol>
    <symbol id="i-phone" viewBox="0 0 24 24"><path d="M5 4h4l2 5-2.5 1.5a11 11 0 005 5L15 13l5 2v4a2 2 0 01-2 2A16 16 0 013 6a2 2 0 012-2z"/></symbol>
    <symbol id="i-mail" viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="14" rx="2"/><path d="M3 7l9 6 9-6"/></symbol>
    <symbol id="i-inbox" viewBox="0 0 24 24"><path d="M3 13l3-8h12l3 8v6H3v-6z"/><path d="M3 13h5l1 3h6l1-3h5"/></symbol>
  </svg>

  <header class="page-header">
    <a class="logo" href="<%= ctx %>/" aria-label="Depot"><i>dp</i>Depot</a>
    <div class="header-right">
      <span class="role-tag">Seeker</span>
      <a class="logout" href="<%= ctx %>/seeker">New need</a>
      <a class="logout" href="<%= ctx %>/logout">Logout</a>
    </div>
  </header>

  <section class="hero" aria-hidden="true">
    <h1>Your best <mark>matches</mark>, ranked for you.</h1>
  </section>

  <main class="page-container wide">

    <section class="form-card need-summary">
      <div>
        <h2><%= HtmlUtil.esc(need.getNeedTitle()) %></h2>
        <p class="subtitle">Offers ranked by area fit (40%), proximity (40%) and price (20%).</p>
        <ul class="chips">
          <li><%= type(need.getNeedSpaceType()) %></li>
          <li><%= f1(need.getRequiredAreaSqm()) %> m²</li>
          <li>Budget ≤ <%= f2(need.getMaximumDailyBudget()) %> / day</li>
          <li>Within <%= f1(need.getMaximumDistanceKm()) %> km</li>
          <li><%= date(need.getNeedStartDate()) %> → <%= date(need.getNeedEndDate()) %></li>
        </ul>
      </div>
    </section>

    <h3 class="results-title">
      <%= results.size() %> matching offer<%= results.size() == 1 ? "" : "s" %>
    </h3>

    <% if (results.isEmpty()) { %>
      <div class="form-card empty-state">
        <svg class="ic ic-xl" aria-hidden="true"><use href="#i-inbox"/></svg>
        <h2>No offers found yet</h2>
        <p class="subtitle">Nothing matches your space type, area, budget, dates and distance right now.
          Try a bigger budget or distance, or different dates &mdash; new offers are added all the time.</p>
        <a class="btn-primary btn-link" href="<%= ctx %>/seeker">Change my need</a>
      </div>
    <% } else { %>
      <div class="offers-grid">
        <% int rank = 1; for (ScoredOffer r : results) { Offer o = r.offer(); %>
          <article class="offer-card">
            <div class="offer-media">
              <svg class="ic ic-xl" aria-hidden="true"><use href="#i-box"/></svg>
              <span class="rank">#<%= rank++ %></span>
              <span class="match-badge"><%= r.totalPercent() %>% match</span>
              <span class="type-label"><%= type(o.getOfferSpaceType()) %></span>
            </div>

            <div class="offer-body">
              <h3 class="offer-title"><%= HtmlUtil.esc(o.getOfferTitle()) %></h3>

              <p class="offer-location">
                <svg class="ic" aria-hidden="true"><use href="#i-pin"/></svg>
                <a href="<%= osmUrl(o.getOfferLatitude(), o.getOfferLongitude()) %>"
                   target="_blank" rel="noopener noreferrer"
                   title="View on OpenStreetMap"><%= coords(o.getOfferLatitude(), o.getOfferLongitude()) %>
                </a>
              </p>

              <div class="offer-stats">
                <div class="stat stat-price">
                  <span class="stat-value"><%= f2(o.getOfferDailyPrice()) %></span>
                  <span class="stat-label">per day</span>
                </div>
                <div class="stat">
                  <svg class="ic" aria-hidden="true"><use href="#i-area"/></svg>
                  <span class="stat-value"><%= f1(o.getAvailableAreaSqm()) %> m²</span>
                  <span class="stat-label">available</span>
                </div>
                <div class="stat">
                  <svg class="ic" aria-hidden="true"><use href="#i-route"/></svg>
                  <span class="stat-value"><%= f1(r.distanceKm()) %> km</span>
                  <span class="stat-label">from you</span>
                </div>
              </div>

              <p class="offer-dates">
                <svg class="ic" aria-hidden="true"><use href="#i-calendar"/></svg>
                <span><%= date(o.getOfferStartDate()) %> → <%= date(o.getOfferEndDate()) %></span>
              </p>

              <% if (o.getOfferDescription() != null && !o.getOfferDescription().isBlank()) { %>
                <p class="offer-desc"><%= HtmlUtil.esc(o.getOfferDescription()) %></p>
              <% } %>

              <% User owner = o.getOwner(); if (owner != null) { %>
                <div class="offer-owner">
                  <span class="owner-name"><svg class="ic" aria-hidden="true"><use href="#i-user"/></svg>
                    <%= HtmlUtil.esc(owner.getFirstName() + " " + owner.getLastName()) %></span>
                  <% if (owner.getPhone() != null && !owner.getPhone().isBlank()) { %>
                    <a href="tel:<%= HtmlUtil.esc(owner.getPhone().replaceAll("[^+0-9]", "")) %>">
                      <svg class="ic" aria-hidden="true"><use href="#i-phone"/></svg><%= HtmlUtil.esc(owner.getPhone()) %></a>
                  <% } %>
                  <a href="mailto:<%= HtmlUtil.esc(owner.getEmail()) %>">
                    <svg class="ic" aria-hidden="true"><use href="#i-mail"/></svg><%= HtmlUtil.esc(owner.getEmail()) %></a>
                </div>
              <% } %>

              <details class="score-details">
                <summary>Why this match?</summary>
                <div class="score-bars">
                  <div class="bar-row"><span>Area <small>40%</small></span>
                    <div class="bar"><i style="width:<%= pct(r.areaScore()) %>%"></i></div><b><%= pct(r.areaScore()) %>%</b></div>
                  <div class="bar-row"><span>Proximity <small>40%</small></span>
                    <div class="bar"><i style="width:<%= pct(r.proximityScore()) %>%"></i></div><b><%= pct(r.proximityScore()) %>%</b></div>
                  <div class="bar-row"><span>Price <small>20%</small></span>
                    <div class="bar"><i style="width:<%= pct(r.priceScore()) %>%"></i></div><b><%= pct(r.priceScore()) %>%</b></div>
                </div>
              </details>
              <a class="btn-primary btn-link"
                                             href="<%= osmRouteUrl(
                                                 need.getNeedLatitude(),
                                                 need.getNeedLongitude(),
                                                 o.getOfferLatitude(),
                                                 o.getOfferLongitude()
                                             ) %>"
                                             target="_blank"
                                             rel="noopener noreferrer">
                                             <svg class="ic" aria-hidden="true">
                                                 <use href="#i-route"/>
                                             </svg>
                                             View itinerary
                                          </a>
            </div>
          </article>
        <% } %>
      </div>
    <% } %>
  </main>
</body>
</html>
