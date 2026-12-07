package com.example.depot.util;

public final class CoordinateValidator {

    private CoordinateValidator() {}

    public static final class Result {
        private final boolean valid;
        private final String message;
        private final Double latitude;
        private final Double longitude;

        private Result(boolean valid, String message, Double lat, Double lng) {
            this.valid = valid;
            this.message = message;
            this.latitude = lat;
            this.longitude = lng;
        }

        public boolean isValid() { return valid; }
        public String getMessage() { return message; }
        public Double getLatitude() { return latitude; }
        public Double getLongitude() { return longitude; }
    }

    public static Result validate(String latStr, String lngStr) {
        if (isBlank(latStr) || isBlank(lngStr)) {
            return fail("Please select a location on the map.");
        }

        double lat;
        double lng;
        try {
            lat = Double.parseDouble(latStr.trim());
            lng = Double.parseDouble(lngStr.trim());
        } catch (NumberFormatException e) {
            return fail("Coordinates must be numeric.");
        }

        if (Double.isNaN(lat) || Double.isInfinite(lat)
                || Double.isNaN(lng) || Double.isInfinite(lng)) {
            return fail("Coordinates are not valid numbers.");
        }
        if (lat < -90 || lat > 90) {
            return fail("Latitude must be between -90 and 90.");
        }
        if (lng < -180 || lng > 180) {
            return fail("Longitude must be between -180 and 180.");
        }

        return new Result(true, null, lat, lng);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static Result fail(String msg) {
        return new Result(false, msg, null, null);
    }
}