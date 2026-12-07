package com.example.depot.util;

import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Parsing/conversion of request parameters only (text -> number / date / enum).
 * It deliberately does NOT check business rules (required, positive, length, ...):
 * those live in the entities' Bean Validation annotations.
 *
 * A blank parameter is returned as null so that the entity constraints (@NotNull, @NotBlank)
 * report it. A non-blank parameter that cannot be converted records an error here.
 */
public final class RequestParams {

    private final HttpServletRequest req;
    private final List<String> errors = new ArrayList<>();

    public RequestParams(HttpServletRequest req) {
        this.req = req;
    }

    /** Trimmed value, or null when missing/blank. */
    public String text(String name) {
        String v = req.getParameter(name);
        if (v == null) return null;
        v = v.trim();
        return v.isEmpty() ? null : v;
    }

    public Double decimal(String name, String label) {
        String raw = text(name);
        if (raw == null) return null;
        try {
            double d = Double.parseDouble(raw);
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new NumberFormatException();
            }
            return d;
        } catch (NumberFormatException e) {
            errors.add(label + " must be a number.");
            return null;
        }
    }

    public LocalDate date(String name, String label) {
        String raw = text(name);
        if (raw == null) return null;
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            errors.add(label + " must be a valid date.");
            return null;
        }
    }

    public <E extends Enum<E>> E enumValue(String name, Class<E> type, String label) {
        String raw = text(name);
        if (raw == null) return null;
        try {
            return Enum.valueOf(type, raw);
        } catch (IllegalArgumentException e) {
            errors.add("Invalid " + label.toLowerCase() + ".");
            return null;
        }
    }

    public void addError(String message) { errors.add(message); }
    public boolean hasErrors() { return !errors.isEmpty(); }
    public List<String> errors() { return errors; }
}
