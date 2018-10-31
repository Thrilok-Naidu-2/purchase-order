package com.marksandspencer.webservice.exception;

public class NoPurchaseOrderFoundException  extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoPurchaseOrderFoundException(final String message) {
        super(message);
    }

}
