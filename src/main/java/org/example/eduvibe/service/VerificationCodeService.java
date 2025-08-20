package org.example.eduvibe.service;

public interface VerificationCodeService {
	void send(String channel, String target, String scene);
	boolean verify(String channel, String target, String scene, String code);
} 