package org.example.eduvibe.exception;

import org.example.eduvibe.dto.AuthDtos;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<AuthDtos.ApiResponse<Void>> badRequest(IllegalArgumentException e) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(AuthDtos.ApiResponse.fail(e.getMessage()));
	}

	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<AuthDtos.ApiResponse<Void>> forbidden(IllegalStateException e) {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(AuthDtos.ApiResponse.fail(e.getMessage()));
	}

	@ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
	public ResponseEntity<AuthDtos.ApiResponse<Void>> validation(Exception e) {
		String msg = "参数校验失败";
		if (e instanceof MethodArgumentNotValidException manve && manve.getBindingResult().getFieldError() != null) {
			msg = manve.getBindingResult().getFieldError().getDefaultMessage();
		}
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(AuthDtos.ApiResponse.fail(msg));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<AuthDtos.ApiResponse<Void>> other(Exception e) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(AuthDtos.ApiResponse.fail("服务器内部错误"));
	}
} 