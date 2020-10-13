package com.marksandspencer.extractor.exception;

public class PurchaseOrderEventHandlerException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PurchaseOrderEventHandlerException(final String message) {
        super(message);
    }

    public PurchaseOrderEventHandlerException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
