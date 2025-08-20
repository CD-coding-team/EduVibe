package org.example.eduvibe.service.impl;

import org.example.eduvibe.service.VerificationCodeService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class VerificationCodeServiceImpl implements VerificationCodeService {
	private static class CodeEntry { String code; long expireAt; }
	private final Map<String, CodeEntry> store = new ConcurrentHashMap<>();
	private final Random random = new Random();

	@Override
	public void send(String channel, String target, String scene) {
		CodeEntry entry = new CodeEntry();
		entry.code = String.format("%06d", random.nextInt(1000000));
		entry.expireAt = Instant.now().plusSeconds(300).toEpochMilli();
		store.put(key(channel, target, scene), entry);
		// 这里可以对接真实的短信/邮件发送；当前仅输出到日志或控制台
		System.out.println("[验证码] " + channel + ":" + target + " scene=" + scene + " code=" + entry.code);
	}

	@Override
	public boolean verify(String channel, String target, String scene, String code) {
		CodeEntry entry = store.get(key(channel, target, scene));
		if (entry == null) return false;
		if (Instant.now().toEpochMilli() > entry.expireAt) { store.remove(key(channel, target, scene)); return false; }
		boolean ok = entry.code.equals(code);
		if (ok) store.remove(key(channel, target, scene));
		return ok;
	}

	private String key(String channel, String target, String scene) { return channel + "|" + target + "|" + scene; }
} 