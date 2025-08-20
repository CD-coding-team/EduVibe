package org.example.eduvibe.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
	private Long userId;
	private String nickname;
	private String email;
	private String phone;
	private String password;
	private String avatar;
	private Integer gender;
	private Integer status;
	private LocalDateTime createTime;
	private LocalDateTime lastLogin;
}
