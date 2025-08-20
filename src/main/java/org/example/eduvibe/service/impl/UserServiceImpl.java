package org.example.eduvibe.service.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.example.eduvibe.dto.AuthDtos;
import org.example.eduvibe.entity.User;
import org.example.eduvibe.mapper.UserMapper;
import org.example.eduvibe.service.UserService;
import org.example.eduvibe.service.VerificationCodeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
	private final UserMapper userMapper;
	private final VerificationCodeService codeService;
	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@Value("${security.jwt.secret}")
	private String jwtSecret;
	@Value("${security.jwt.issuer}")
	private String jwtIssuer;
	@Value("${security.jwt.expire-minutes}")
	private long jwtExpireMinutes;

	public UserServiceImpl(UserMapper userMapper, VerificationCodeService codeService) {
		this.userMapper = userMapper;
		this.codeService = codeService;
	}

	@Override
	@Transactional
	public User registerByPassword(AuthDtos.RegisterByPasswordRequest request) {
		ensureIdentifierPresent(request.getEmail(), request.getPhone());
		checkUniqueness(request.getEmail(), request.getPhone());
		User user = buildNewUser(request.getNickname(), request.getEmail(), request.getPhone(), request.getGender());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		userMapper.insert(user);
		return user;
	}

	@Override
	@Transactional
	public User registerByCode(AuthDtos.RegisterByCodeRequest request) {
		ensureIdentifierPresent(request.getEmail(), request.getPhone());
		checkUniqueness(request.getEmail(), request.getPhone());
		String channel = request.getEmail() != null && !request.getEmail().isBlank() ? "email" : "phone";
		String target = request.getEmail() != null && !request.getEmail().isBlank() ? request.getEmail() : request.getPhone();
		if (!codeService.verify(channel, target, "register", request.getCode())) {
			throw new IllegalArgumentException("验证码错误或已过期");
		}
		User user = buildNewUser(request.getNickname(), request.getEmail(), request.getPhone(), request.getGender());
		userMapper.insert(user);
		return user;
	}

	@Override
	@Transactional
	public AuthDtos.LoginResponse loginByPassword(AuthDtos.LoginPasswordRequest request) {
		Optional<User> optional = request.getIdentifier().contains("@") ?
				userMapper.findByEmail(request.getIdentifier()) : userMapper.findByPhone(request.getIdentifier());
		User user = optional.orElseThrow(() -> new IllegalArgumentException("用户不存在或密码错误"));
		if (user.getPassword() == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new IllegalArgumentException("用户不存在或密码错误");
		}
		if (user.getStatus() != null && user.getStatus() == 1) {
			throw new IllegalStateException("账号已被封禁");
		}
		userMapper.updateLastLogin(user.getUserId(), LocalDateTime.now());
		return toLoginResponse(user);
	}

	@Override
	@Transactional
	public AuthDtos.LoginResponse loginByCode(AuthDtos.LoginCodeRequest request) {
		Optional<User> optional = request.getChannel().equals("email") ?
				userMapper.findByEmail(request.getTarget()) : userMapper.findByPhone(request.getTarget());
		User user = optional.orElseThrow(() -> new IllegalArgumentException("用户不存在"));
		if (!codeService.verify(request.getChannel(), request.getTarget(), "login", request.getCode())) {
			throw new IllegalArgumentException("验证码错误或已过期");
		}
		if (user.getStatus() != null && user.getStatus() == 1) {
			throw new IllegalStateException("账号已被封禁");
		}
		userMapper.updateLastLogin(user.getUserId(), LocalDateTime.now());
		return toLoginResponse(user);
	}

	private User buildNewUser(String nickname, String email, String phone, Integer gender) {
		User user = new User();
		user.setNickname(nickname != null && !nickname.isBlank() ? nickname : generateDefaultNickname());
		user.setEmail(email);
		user.setPhone(phone);
		user.setAvatar("D:\\backupsFile\\eduVibe\\image\\moren.png");
		user.setGender(normalizeGender(gender));
		user.setStatus(0);
		user.setCreateTime(LocalDateTime.now());
		user.setLastLogin(null);
		return user;
	}

	private void ensureIdentifierPresent(String email, String phone) {
		if ((email == null || email.isBlank()) && (phone == null || phone.isBlank())) {
			throw new IllegalArgumentException("邮箱或手机号至少填写一个");
		}
	}

	private void checkUniqueness(String email, String phone) {
		if (email != null && !email.isBlank() && userMapper.existsByEmail(email)) {
			throw new IllegalArgumentException("邮箱已存在");
		}
		if (phone != null && !phone.isBlank() && userMapper.existsByPhone(phone)) {
			throw new IllegalArgumentException("手机号已存在");
		}
	}

	private String generateToken(User user) {
		Algorithm algorithm = Algorithm.HMAC256(jwtSecret);
		Date now = new Date();
		Date expireAt = Date.from(LocalDateTime.now().plus(jwtExpireMinutes, ChronoUnit.MINUTES)
				.atZone(java.time.ZoneId.systemDefault()).toInstant());
		return JWT.create()
				.withIssuer(jwtIssuer)
				.withIssuedAt(now)
				.withExpiresAt(expireAt)
				.withSubject(String.valueOf(user.getUserId()))
				.withClaim("nickname", user.getNickname())
				.sign(algorithm);
	}

	private AuthDtos.LoginResponse toLoginResponse(User user) {
		String token = generateToken(user);
		return new AuthDtos.LoginResponse(user.getUserId(), user.getNickname(), user.getAvatar(), token);
	}

	private String generateDefaultNickname() {
		String numbers = UUID.randomUUID().toString().replaceAll("[^0-9]", "");
		String six = numbers.length() >= 6 ? numbers.substring(0, 6) : String.format("%06d", Math.abs(numbers.hashCode()) % 1000000);
		return "用户_" + six;
	}

	private Integer normalizeGender(Integer gender) {
		if (gender == null) return 0;
		return (gender == 0 || gender == 1 || gender == 2) ? gender : 0;
	}
} 