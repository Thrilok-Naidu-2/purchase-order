package com.marksandspencer.extractor.exception;

public class EventMessageHandlerException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EventMessageHandlerException(final String message) {
        super(message);
    }

    public EventMessageHandlerException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
