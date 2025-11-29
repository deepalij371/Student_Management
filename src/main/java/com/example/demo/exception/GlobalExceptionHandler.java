package com.example.demo.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import com.example.demo.dto.ErrorResponse;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler 
{
	
	// 1. Handle Resource Not Found Exception
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleResourceNotFound(
			ResourceNotFoundException ex, 
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.NOT_FOUND.value(),
	            ex.getMessage(),
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
	}

	// 2. Handle Validation Errors (@Valid)
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidationErrors(
			MethodArgumentNotValidException ex,
			HttpServletRequest request) 
	{
	    Map<String, String> fieldErrors = new HashMap<>();
	    ex.getBindingResult().getFieldErrors().forEach(error ->
	        fieldErrors.put(error.getField(), error.getDefaultMessage())
	    );

	    Map<String, Object> response = new HashMap<>();
	    response.put("status", HttpStatus.BAD_REQUEST.value());
	    response.put("error", "Validation Failed");
	    response.put("message", "Invalid input data");
	    response.put("fieldErrors", fieldErrors);
	    response.put("timestamp", LocalDateTime.now());
	    response.put("path", request.getRequestURI());

	    return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
	}

	// 3. Handle Duplicate Resource Exception
	@ExceptionHandler(DuplicateResourceException.class)
	public ResponseEntity<ErrorResponse> handleDuplicateResource(
			DuplicateResourceException ex,
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.CONFLICT.value(),
	            ex.getMessage(),
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.CONFLICT);
	}

	// 4. Handle Bad Credentials (Login failures)
	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ErrorResponse> handleBadCredentials(
			BadCredentialsException ex,
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.UNAUTHORIZED.value(),
	            "Invalid username or password",
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
	}

	// 5. Handle Authentication Exceptions
	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ErrorResponse> handleAuthenticationException(
			AuthenticationException ex,
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.UNAUTHORIZED.value(),
	            "Authentication failed: " + ex.getMessage(),
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
	}

	// 6. Handle JWT Expired Token
	@ExceptionHandler(ExpiredJwtException.class)
	public ResponseEntity<ErrorResponse> handleExpiredJwtException(
			ExpiredJwtException ex,
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.UNAUTHORIZED.value(),
	            "JWT token has expired. Please login again",
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
	}

	// 7. Handle JWT Signature Exception
	@ExceptionHandler(SignatureException.class)
	public ResponseEntity<ErrorResponse> handleSignatureException(
			SignatureException ex,
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.UNAUTHORIZED.value(),
	            "Invalid JWT signature",
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
	}

	// 8. Handle Malformed JWT
	@ExceptionHandler(MalformedJwtException.class)
	public ResponseEntity<ErrorResponse> handleMalformedJwtException(
			MalformedJwtException ex,
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.BAD_REQUEST.value(),
	            "Malformed JWT token",
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}

	// 9. Handle Invalid Request Body (JSON parse errors)
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
			HttpMessageNotReadableException ex,
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.BAD_REQUEST.value(),
	            "Invalid request body format. Please check your JSON",
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}

	// 10. Handle Method Argument Type Mismatch
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponse> handleTypeMismatch(
			MethodArgumentTypeMismatchException ex,
			HttpServletRequest request) 
	{
	    String message = String.format("Invalid value '%s' for parameter '%s'. Expected type: %s",
	            ex.getValue(),
	            ex.getName(),
	            ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "unknown");

	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.BAD_REQUEST.value(),
	            message,
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}

	// 11. Handle Missing Request Parameters
	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ErrorResponse> handleMissingParams(
			MissingServletRequestParameterException ex,
			HttpServletRequest request) 
	{
	    String message = String.format("Required parameter '%s' is missing", ex.getParameterName());

	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.BAD_REQUEST.value(),
	            message,
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}

	// 12. Handle Unsupported HTTP Method
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleMethodNotSupported(
			HttpRequestMethodNotSupportedException ex,
			HttpServletRequest request) 
	{
	    String message = String.format("HTTP method '%s' is not supported for this endpoint. Supported methods: %s",
	            ex.getMethod(),
	            ex.getSupportedHttpMethods());

	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.METHOD_NOT_ALLOWED.value(),
	            message,
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.METHOD_NOT_ALLOWED);
	}

	// 13. Handle 404 - No Handler Found
	@ExceptionHandler(NoHandlerFoundException.class)
	public ResponseEntity<ErrorResponse> handleNoHandlerFound(
			NoHandlerFoundException ex,
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.NOT_FOUND.value(),
	            "Endpoint not found: " + ex.getRequestURL(),
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
	}

	// 14. Handle Illegal Argument Exception
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgument(
			IllegalArgumentException ex,
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.BAD_REQUEST.value(),
	            ex.getMessage(),
	            LocalDateTime.now()
	    );
	    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
	}

	// 15. Handle All Other Exceptions (Catch-all)
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGlobalException(
			Exception ex,
			HttpServletRequest request) 
	{
	    ErrorResponse error = new ErrorResponse(
	            HttpStatus.INTERNAL_SERVER_ERROR.value(),
	            "An unexpected error occurred. Please try again later",
	            LocalDateTime.now()
	    );
	    
	    // Log the actual exception for debugging (you can add logger here)
	    ex.printStackTrace();
	    
	    return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
	}
}
