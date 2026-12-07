package com.example.depot.util;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** Turns a ConstraintViolationException into user-friendly, de-duplicated messages. */
public final class ConstraintMessages {

    private ConstraintMessages() {}

    public static List<String> of(ConstraintViolationException e) {
        // Sorted by property path so the order is stable, then de-duplicated by message.
        TreeSet<ConstraintViolation<?>> sorted = new TreeSet<>((a, b) -> {
            int c = a.getPropertyPath().toString().compareTo(b.getPropertyPath().toString());
            return c != 0 ? c : a.getMessage().compareTo(b.getMessage());
        });
        sorted.addAll(e.getConstraintViolations());

        List<String> messages = new ArrayList<>();
        for (ConstraintViolation<?> v : sorted) {
            if (!messages.contains(v.getMessage())) {
                messages.add(v.getMessage());
            }
        }
        return messages;
    }
}
