package com.marksandspencer.webservice.controller;

import com.marksandspencer.utils.exception.ApplicationNameMissing;
import com.marksandspencer.webservice.domain.response.MessageResponse;
import com.marksandspencer.webservice.exception.NoPurchaseOrderFoundException;
import com.marksandspencer.webservice.exception.ServerException;
import com.marksandspencer.webservice.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.util.UUID;


@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final String SEMICOLON = "  ;  ";

	private static final String COLON = "  :  ";

	@ExceptionHandler(Exception.class)
	public ResponseEntity<MessageResponse> handleException(final Exception ex) {
		String errorRef = logError(ex);

		return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + SEMICOLON + errorRef), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
															 HttpHeaders headers, HttpStatus status, WebRequest request) {
		if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
			request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST);
		}
		String errorRef = logError(ex);
		return new ResponseEntity<>(new MessageResponse(status.getReasonPhrase() + SEMICOLON + errorRef), headers, status);
	}


	@ExceptionHandler(NoPurchaseOrderFoundException.class)
	public ResponseEntity<MessageResponse> noPurchaseOrderFoundException(final NoPurchaseOrderFoundException ex) {
		String errorRef = logError(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(ValidationException.class)
	public ResponseEntity<MessageResponse> validationExceptionHandler(final ValidationException ex) {
		String errorRef = logError(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()  + COLON + errorRef ), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(ServerException.class)
	public ResponseEntity<MessageResponse> serverExceptionHandler(final ServerException ex) {
		String errorRef = logError(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(ApplicationNameMissing.class)
	public ResponseEntity<MessageResponse> applicationNameMissingException(final ApplicationNameMissing ex) {
		String errorRef = logError(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage() + SEMICOLON + errorRef), HttpStatus.BAD_REQUEST);
	}

	private String logError(Exception ex) {
		String errorRef = "Error Reference: " + UUID.randomUUID();
		logger.error(errorRef, ex);
		return errorRef;
	}

}