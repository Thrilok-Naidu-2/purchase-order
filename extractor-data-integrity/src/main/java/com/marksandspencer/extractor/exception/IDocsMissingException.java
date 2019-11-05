package com.marksandspencer.extractor.exception;

public class IDocsMissingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public IDocsMissingException(final String message) {
        super(message);
    }

    public IDocsMissingException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
