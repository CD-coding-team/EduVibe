package org.example.eduvibe.service;

import org.example.eduvibe.dto.AuthDtos;
import org.example.eduvibe.entity.User;

public interface UserService {
	User registerByPassword(AuthDtos.RegisterByPasswordRequest request);
	User registerByCode(AuthDtos.RegisterByCodeRequest request);
	AuthDtos.LoginResponse loginByPassword(AuthDtos.LoginPasswordRequest request);
	AuthDtos.LoginResponse loginByCode(AuthDtos.LoginCodeRequest request);
} 