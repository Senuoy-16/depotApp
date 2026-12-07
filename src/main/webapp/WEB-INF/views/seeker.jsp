<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.example.depot.enums.SpaceType" %>
<%@ page import="com.example.depot.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    @SuppressWarnings("unchecked")
    List<String> errors = (List<String>) request.getAttribute("errors");
    String selectedType = request.getParameter("spaceType");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Submit a need</title>
  <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700&display=swap">
  <link rel="stylesheet" href="<%= ctx %>/css/forms.css?v=4">
</head>
<body>
  <header class="page-header">
    <a class="logo" href="<%= ctx %>/" aria-label="Depot"><i>dp</i>Depot</a>
    <div class="header-right">
      <span class="role-tag">Seeker</span>
      <a class="logout" href="<%= ctx %>/logout">Logout</a>
    </div>
  </header>

  <section class="hero" aria-hidden="true">
    <h1>Find the <mark>storage</mark> you need, at your price.</h1>
  </section>

  <main class="page-container">
    <form class="form-card" method="post" action="<%= ctx %>/seeker" novalidate>
      <h2>Submit a need</h2>
      <p class="subtitle">Describe the space you are looking for and pin your location on the map.</p>

      <% if (errors != null && !errors.isEmpty()) { %>
        <div class="form-alert" role="alert">
          <ul>
            <% for (String msg : errors) { %><li><%= HtmlUtil.esc(msg) %></li><% } %>
          </ul>
        </div>
      <% } %>

      <div class="form-grid">
        <div class="form-field full">
          <label for="title">Title</label>
          <input type="text" id="title" name="title" maxlength="150" required
                 value="<%= HtmlUtil.esc(request.getParameter("title")) %>">
        </div>

        <div class="form-field full">
          <label for="description">Description</label>
          <textarea id="description" name="description" maxlength="2000"><%= HtmlUtil.esc(request.getParameter("description")) %></textarea>
        </div>

        <div class="form-field">
          <label for="spaceType">Space type</label>
          <select id="spaceType" name="spaceType" required>
            <option value="">Select a type</option>
            <% for (SpaceType t : SpaceType.values()) { %>
              <option value="<%= t.name() %>" <%= t.name().equals(selectedType) ? "selected" : "" %>>
                <%= t.name().replace('_', ' ') %>
              </option>
            <% } %>
          </select>
        </div>

        <div class="form-field">
          <label for="requiredArea">Required area (m²)</label>
          <input type="number" id="requiredArea" name="requiredArea" min="0" step="any" required
                 value="<%= HtmlUtil.esc(request.getParameter("requiredArea")) %>">
        </div>

        <div class="form-field">
          <label for="maxDailyBudget">Maximum daily budget</label>
          <input type="number" id="maxDailyBudget" name="maxDailyBudget" min="0" step="any" required
                 value="<%= HtmlUtil.esc(request.getParameter("maxDailyBudget")) %>">
        </div>

        <div class="form-field">
          <label for="maxDistanceKm">Maximum distance (km)</label>
          <input type="number" id="maxDistanceKm" name="maxDistanceKm" min="0" step="any" required
                 value="<%= HtmlUtil.esc(request.getParameter("maxDistanceKm")) %>">
        </div>

        <div class="form-field">
          <label for="startDate">Needed from</label>
          <input type="date" id="startDate" name="startDate" required
                 value="<%= HtmlUtil.esc(request.getParameter("startDate")) %>">
        </div>

        <div class="form-field">
          <label for="endDate">Needed until</label>
          <input type="date" id="endDate" name="endDate" required
                 value="<%= HtmlUtil.esc(request.getParameter("endDate")) %>">
        </div>

        <div class="form-field full">
          <jsp:include page="/WEB-INF/views/location-picker.jsp">
            <jsp:param name="id" value="seeker" />
          </jsp:include>
        </div>
      </div>

      <div class="form-actions">
        <button type="submit" class="btn-primary">Submit need</button>
      </div>
    </form>
  </main>
</body>
</html>