package com.marksandspencer.stack.Exception;

public class GenericPurchaseOrderException extends RuntimeException{
    public GenericPurchaseOrderException(String exceptionMessage) {
        super(exceptionMessage);
    }
}
