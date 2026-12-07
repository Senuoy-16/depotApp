<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%!
    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String num(String raw, String fallback) {
        return (raw != null && raw.matches("-?\\d{1,3}(\\.\\d{1,6})?")) ? raw : fallback;
    }
%>
<%
    // Optional parameters passed with <jsp:param>:
    //   id      -> unique instance id (letters, digits, - and _ only)
    //   centerLat, centerLng, zoom -> initial map view
    String rawId = request.getParameter("id");
    String pid = (rawId != null && rawId.matches("[A-Za-z0-9_-]{1,40}")) ? rawId : "location";

    String centerLat = num(request.getParameter("centerLat"), "20");
    String centerLng = num(request.getParameter("centerLng"), "0");
    String zoom      = num(request.getParameter("zoom"), "2");

    String locationError = esc((String) request.getAttribute("locationError"));
    boolean assetsLoaded = request.getAttribute("locationPickerAssetsLoaded") != null;
    request.setAttribute("locationPickerAssetsLoaded", Boolean.TRUE);

    String ctx = request.getContextPath();
%>

<% if (!assetsLoaded) { %>
<link rel="stylesheet"
      href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"
      integrity="sha256-p4NxAoJBhIIN+hmNHrzRCf9tD/miZyoHS5obTRR9BMY="
      crossorigin="">
<link rel="stylesheet" href="<%= ctx %>/css/location-picker.css">
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"
        integrity="sha256-20nQCchB9co0qIjJZRGuk2/Z9VM+kNiyxNV1lvTlZBo="
        crossorigin=""></script>
<script src="<%= ctx %>/js/location-picker.js" defer></script>
<% } %>

<div class="location-picker"
     data-location-picker
     data-lp-id="<%= pid %>"
     data-center-lat="<%= centerLat %>"
     data-center-lng="<%= centerLng %>"
     data-zoom="<%= zoom %>">

    <label class="lp-label" for="<%= pid %>-search">Location</label>

    <div class="lp-search">
        <input type="text"
               id="<%= pid %>-search"
               class="lp-search-input"
               data-role="search"
               placeholder="Search a city, neighborhood, street or address"
               autocomplete="off"
               role="combobox"
               aria-expanded="false"
               aria-controls="<%= pid %>-results"
               aria-autocomplete="list">
        <span class="lp-spinner" data-role="spinner" hidden aria-hidden="true"></span>
        <ul class="lp-results" id="<%= pid %>-results" data-role="results" role="listbox" hidden></ul>
    </div>

    <p class="lp-status" data-role="status" aria-live="polite" hidden></p>

    <div class="lp-map" data-role="map"></div>

    <div class="lp-selected" data-role="selected-box">
        <span class="lp-selected-label">Selected location:</span>
        <span class="lp-selected-text lp-empty" data-role="selected-text">No location selected</span>
        <button type="button" class="lp-clear" data-role="clear" hidden>Clear</button>
    </div>

    <p class="lp-error" data-role="error" role="alert" <%= locationError.isEmpty() ? "hidden" : "" %>><%= locationError %></p>

    <%-- Coordinates are the primary data. These must stay inside the parent <form>. --%>
    <input type="hidden" name="latitude"  data-role="lat">
    <input type="hidden" name="longitude" data-role="lng">
</div>