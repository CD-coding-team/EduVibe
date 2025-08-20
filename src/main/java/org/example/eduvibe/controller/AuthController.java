package org.example.eduvibe.controller;

import jakarta.validation.Valid;
import org.example.eduvibe.dto.AuthDtos;
import org.example.eduvibe.entity.User;
import org.example.eduvibe.service.UserService;
import org.example.eduvibe.service.VerificationCodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final UserService userService;
	private final VerificationCodeService codeService;

	public AuthController(UserService userService, VerificationCodeService codeService) {
		this.userService = userService;
		this.codeService = codeService;
	}

	@PostMapping("/send-code")
	public ResponseEntity<AuthDtos.ApiResponse<Void>> sendCode(@Valid @RequestBody AuthDtos.SendCodeRequest req) {
		codeService.send(req.getChannel(), req.getTarget(), req.getScene());
		return ResponseEntity.ok(AuthDtos.ApiResponse.ok("验证码已发送", null));
	}

	@PostMapping("/login")
	public ResponseEntity<AuthDtos.ApiResponse<AuthDtos.LoginResponse>> loginPassword(@Valid @RequestBody AuthDtos.LoginPasswordRequest req) {
		var resp = userService.loginByPassword(req);
		return ResponseEntity.ok(AuthDtos.ApiResponse.ok("登录成功", resp));
	}

	@PostMapping("/login/code")
	public ResponseEntity<AuthDtos.ApiResponse<AuthDtos.LoginResponse>> loginCode(@Valid @RequestBody AuthDtos.LoginCodeRequest req) {
		var resp = userService.loginByCode(req);
		return ResponseEntity.ok(AuthDtos.ApiResponse.ok("登录成功", resp));
	}

	@PostMapping("/register")
	public ResponseEntity<AuthDtos.ApiResponse<User>> registerPassword(@Valid @RequestBody AuthDtos.RegisterByPasswordRequest req) {
		var user = userService.registerByPassword(req);
		return ResponseEntity.ok(AuthDtos.ApiResponse.ok("注册成功", user));
	}

	@PostMapping("/register/code")
	public ResponseEntity<AuthDtos.ApiResponse<User>> registerCode(@Valid @RequestBody AuthDtos.RegisterByCodeRequest req) {
		var user = userService.registerByCode(req);
		return ResponseEntity.ok(AuthDtos.ApiResponse.ok("注册成功", user));
	}
} 