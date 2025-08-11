package mediahub.user_auth.user_auth.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;

import mediahub.user_auth.user_auth.exception.UserNotFoundException;
import mediahub.user_auth.user_auth.exception.UserRegisterException;
import mediahub.user_auth.user_auth.model.User;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public class UserRepository {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	private String generateUserId() {
		return "user-"+UUID.randomUUID().toString();
	}

	public User save(User user) {
		user.setUserId(generateUserId());
		String sql = """
				    INSERT INTO users (user_id, email,  password,role, created_at, updated_at)
				    VALUES (?, ?, ?, ?, ?, ?)
				""";

		Timestamp currentTime = Timestamp.valueOf(LocalDateTime.now());

		int rows = jdbcTemplate.update(sql,user.getUserId(), user.getEmail(), user.getPassword(), user.getRole().name(), currentTime,
				currentTime);
		if (rows == 1) {
			return user;
		} else {
			throw new UserRegisterException();
		}
	}

	public User findByEmail(String email) {
		String sql = "SELECT user_id, email, password, role FROM users WHERE email = ?";
		try {
			User user = jdbcTemplate.queryForObject(sql, new UserRowMapper(), email);
			return user;
		} catch (RuntimeException ex) {
			throw new UsernameNotFoundException("could not found user with that id");
		}
	}

	public boolean existsByEmail(String userEmail) {
		String sql = "SELECT email FROM users WHERE email = ?";
		try {
			jdbcTemplate.queryForObject(sql, String.class, userEmail);
			return true;
		} catch (EmptyResultDataAccessException ex) {
			return false;
		} 
	}

}
