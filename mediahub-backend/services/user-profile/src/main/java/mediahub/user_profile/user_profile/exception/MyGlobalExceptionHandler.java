package mediahub.user_profile.user_profile.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import jakarta.validation.ConstraintViolationException;
import mediahub.dto.ApiResponse;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class MyGlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> myMethodArgumentNotValidException(MethodArgumentNotValidException e) {
		Map<String, String> response = new HashMap<>();
		e.getBindingResult().getAllErrors().forEach(err -> {
			String fieldName = ((FieldError) err).getField();
			String message = err.getDefaultMessage();
			response.put(fieldName, message);
		});
		return new ResponseEntity<Map<String, String>>(response, HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiResponse<Void>> handleConstraintViolationException(ConstraintViolationException e) {
		ApiResponse<Void> response = new ApiResponse<Void>();
		response.setSuccess(false);
		response.setMessage(e.getMessage());
		return new ResponseEntity<ApiResponse<Void>>(response, HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(UserRegisterException.class)
	public ResponseEntity<ApiResponse<Void>> userRegisterException(UserRegisterException e) {
		ApiResponse<Void> response = new ApiResponse<Void>();
		response.setSuccess(false);
		response.setMessage(e.getMessage());
		return new ResponseEntity<ApiResponse<Void>>(response, HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler(UnAuthorizedException.class)
	public ResponseEntity<ApiResponse<Void>> AnAuthException(UnAuthorizedException e) {
		ApiResponse<Void> response = new ApiResponse<Void>();
		response.setSuccess(false);
		response.setMessage(e.getMessage());
		return new ResponseEntity<ApiResponse<Void>>(response, HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<ApiResponse<Void>> handleApiException(RuntimeException e) {
		ApiResponse<Void> response = new ApiResponse<>();
		response.setMessage(e.getMessage());
		response.setSuccess(false);
		return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
	}


}
