package org.example.eduvibe.mapper;

import org.apache.ibatis.annotations.*;
import org.example.eduvibe.entity.User;

import java.time.LocalDateTime;
import java.util.Optional;

@Mapper
public interface UserMapper {
	@Select("SELECT * FROM `user` WHERE user_id = #{userId}")
	Optional<User> findById(@Param("userId") Long userId);

	@Select("SELECT * FROM `user` WHERE email = #{email}")
	Optional<User> findByEmail(@Param("email") String email);

	@Select("SELECT * FROM `user` WHERE phone = #{phone}")
	Optional<User> findByPhone(@Param("phone") String phone);

	@Select("SELECT COUNT(1) FROM `user` WHERE email = #{email}")
	boolean existsByEmail(@Param("email") String email);

	@Select("SELECT COUNT(1) FROM `user` WHERE phone = #{phone}")
	boolean existsByPhone(@Param("phone") String phone);

	@Insert("INSERT INTO `user`(nickname, email, phone, password, avatar, gender, status, create_time, last_login) " +
			"VALUES(#{nickname}, #{email}, #{phone}, #{password}, #{avatar}, #{gender}, #{status}, #{createTime}, #{lastLogin})")
	@Options(useGeneratedKeys = true, keyProperty = "userId")
	int insert(User user);

	@Update("UPDATE `user` SET last_login = #{lastLogin} WHERE user_id = #{userId}")
	int updateLastLogin(@Param("userId") Long userId, @Param("lastLogin") LocalDateTime lastLogin);
} 