package com.library.exception;

// ── Generic application exception ──────────────────────────────────────────
public class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);
    }
}