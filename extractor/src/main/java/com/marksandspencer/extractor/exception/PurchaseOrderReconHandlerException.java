package com.marksandspencer.extractor.exception;

public class PurchaseOrderReconHandlerException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PurchaseOrderReconHandlerException(final String message) {
        super(message);
    }

    public PurchaseOrderReconHandlerException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
