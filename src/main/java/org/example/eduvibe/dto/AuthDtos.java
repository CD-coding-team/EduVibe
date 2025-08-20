package org.example.eduvibe.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class AuthDtos {
	@Data
	public static class SendCodeRequest {
		@NotBlank
		private String channel; // email | phone
		@NotBlank
		private String target;  // 目标邮箱或手机号
		@NotBlank
		private String scene;   // login | register
	}

	@Data
	public static class LoginPasswordRequest {
		@NotBlank
		private String identifier; // email or phone
		@NotBlank
		@Size(min = 6, max = 100)
		private String password;
	}

	@Data
	public static class LoginCodeRequest {
		@NotBlank
		private String channel; // email | phone
		@NotBlank
		private String target;
		@NotBlank
		@Size(min = 4, max = 8)
		private String code;
	}

	@Data
	public static class RegisterByPasswordRequest {
		@Size(min = 2, max = 50)
		private String nickname;
		@Email
		private String email;
		@Pattern(regexp = "^\\+?[0-9\\-]{6,20}$")
		private String phone;
		@NotBlank
		@Size(min = 6, max = 100)
		private String password;
		@Min(0) @Max(2)
		private Integer gender;
	}

	@Data
	public static class RegisterByCodeRequest {
		@Size(min = 2, max = 50)
		private String nickname;
		@Email
		private String email;
		@Pattern(regexp = "^\\+?[0-9\\-]{6,20}$")
		private String phone;
		@NotBlank
		@Size(min = 4, max = 8)
		private String code;
		@Min(0) @Max(2)
		private Integer gender;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class LoginResponse {
		private Long userId;
		private String nickname;
		private String avatar;
		private String token;
	}

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class ApiResponse<T> {
		private boolean success;
		private String message;
		private T data;

		public static <T> ApiResponse<T> ok(T data) { return new ApiResponse<>(true, null, data); }
		public static <T> ApiResponse<T> ok(String message, T data) { return new ApiResponse<>(true, message, data); }
		public static <T> ApiResponse<T> fail(String message) { return new ApiResponse<>(false, message, null); }
	}
} 