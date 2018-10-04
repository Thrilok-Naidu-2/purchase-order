package com.marksandspencer.webservice.meta.controller;

import com.marksandspencer.webservice.meta.domain.response.MessageResponse;
import com.marksandspencer.webservice.meta.exception.ServerException;
import com.marksandspencer.webservice.meta.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.util.UUID;


@ControllerAdvice
@RestController
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final String COLON = "  :  ";

	@ExceptionHandler(Exception.class)
	public final ResponseEntity<MessageResponse> handleException(final Exception ex) {
		String errorRef = logError(ex);

		return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + COLON + errorRef), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(value = { ValidationException.class })
	protected final ResponseEntity<MessageResponse> handleSchemaValidationExceptions(ValidationException ex) {
		String errorRef = logError(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()  + COLON + errorRef), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(ServerException.class)
	public final ResponseEntity<MessageResponse> serverExceptionHandler(final ServerException ex) {
		String errorRef = logError(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + errorRef), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	protected final ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
                                                             HttpHeaders headers, HttpStatus status, WebRequest request) {
		if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
			request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST);
		}
		String errorRef = logError(ex);
		return new ResponseEntity<>(new MessageResponse(status.getReasonPhrase() + COLON + errorRef), headers, status);
	}

	private String logError(Exception ex) {
		String errorRef = "Error Reference: " + UUID.randomUUID();
		logger.error(errorRef, ex);
		return errorRef;
	}

}