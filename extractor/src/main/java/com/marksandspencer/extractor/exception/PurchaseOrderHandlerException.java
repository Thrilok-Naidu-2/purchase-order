package com.marksandspencer.extractor.exception;

public class PurchaseOrderHandlerException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PurchaseOrderHandlerException(final String message) {
        super(message);
    }

    public PurchaseOrderHandlerException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
