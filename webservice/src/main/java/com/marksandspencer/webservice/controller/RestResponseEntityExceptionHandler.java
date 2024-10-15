package com.marksandspencer.webservice.controller;

import com.marksandspencer.utils.exception.ApplicationNameMissing;
import com.marksandspencer.webservice.domain.response.MessageResponse;
import com.marksandspencer.webservice.exception.NoPurchaseOrderFoundException;
import com.marksandspencer.webservice.exception.ServerException;
import com.marksandspencer.webservice.exception.ValidationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.util.UUID;

import static org.springframework.web.context.request.RequestAttributes.SCOPE_REQUEST;


@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String SEMICOLON = "  ;  ";

    private static final String COLON = "  :  ";

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleException(final Exception ex) {
        String errorRef = logError(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + SEMICOLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /*@Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers, HttpStatus status, WebRequest request) {
        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, SCOPE_REQUEST);
        }
        String errorRef = logError(ex);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(status.getReasonPhrase() + SEMICOLON + errorRef), headers, status);
    }*/

    @Override

    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {

        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(statusCode)) {

            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, RequestAttributes.SCOPE_REQUEST);

        }

        HttpHeaders customHeader = new HttpHeaders();

        customHeader.setContentType(MediaType.APPLICATION_JSON);

        String errorRef = logError(ex);

        HttpStatus httpStatus = HttpStatus.valueOf(statusCode.value());

        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), customHeader, httpStatus);

    }



    @ExceptionHandler(NoPurchaseOrderFoundException.class)
    public ResponseEntity<MessageResponse> noPurchaseOrderFoundException(final NoPurchaseOrderFoundException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<MessageResponse> validationExceptionHandler(final ValidationException ex) {
        String errorRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()  + COLON + errorRef), headers, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ServerException.class)
    public ResponseEntity<MessageResponse> serverExceptionHandler(final ServerException ex) {
        String errorRef = logError(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(ApplicationNameMissing.class)
    public ResponseEntity<MessageResponse> applicationNameMissingException(final ApplicationNameMissing ex) {
        String errorRef = logInfo(ex);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + SEMICOLON + errorRef), headers, HttpStatus.BAD_REQUEST);
    }
    
    @Override
    protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        logInfo(ex);
        HttpHeaders customHeader = new HttpHeaders();
        customHeader.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()), customHeader, HttpStatus.BAD_REQUEST);
    }

    private String logInfo(Exception ex) {
        String infoRef = "Error Reference: " + UUID.randomUUID();
        //purposefully skipping this endpoint exception as its from prometheus which we don't use anymore
        if (!ex.getMessage().contains("No endpoint GET /metrics")) {
            logger.info(infoRef, ex);
        }
        return infoRef;
    }

    private String logError(Exception ex) {
        String errorRef = "Error Reference: " + UUID.randomUUID();
        logger.error(errorRef, ex);
        return errorRef;
    }
    
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String infoRef = logInfo(ex);
        HttpHeaders customHeader = new HttpHeaders();
        customHeader.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), customHeader, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String infoRef = logInfo(ex);
        HttpHeaders customHeader = new HttpHeaders();
        customHeader.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), customHeader, HttpStatus.NOT_FOUND);
    }
    //TODO: Remove handleHttpMediaTypeNotSupported function during Springboot upgrade
}
