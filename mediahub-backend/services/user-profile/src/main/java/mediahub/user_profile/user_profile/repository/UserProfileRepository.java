package mediahub.user_profile.user_profile.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import mediahub.user_profile.user_profile.exception.UserNotFoundException;
import mediahub.user_profile.user_profile.exception.UserProfileUpdateException;
import mediahub.user_profile.user_profile.exception.UserRegisterException;
import mediahub.user_profile.user_profile.model.UserProfile;

@Repository
public class UserProfileRepository {

	@Autowired
	JdbcTemplate jdbcTemplate;

	private String generateUsername(String firstName, String lastName) {
		String normalizedFirst = firstName.trim().toLowerCase();
		String normalizedLast = lastName.trim().toLowerCase();
		String uuid = UUID.randomUUID().toString().substring(0, 8); // Optional: shorter UUID

		return String.format("user-%s-%s-%s", normalizedFirst, normalizedLast, uuid);
	}


	public UserProfile save(UserProfile userProfile) {
	    String query = """
	        INSERT INTO user_profiles (
	            user_id, user_name, first_name, last_name, email, age, created_at, updated_at
	        )
	        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
	    """;

	    userProfile.setUserName(generateUsername(userProfile.getFirstName(), userProfile.getLastName()));
	    Timestamp currentTime = Timestamp.valueOf(LocalDateTime.now());
	    int rows = jdbcTemplate.update(query,
	        userProfile.getUserId(),
	        userProfile.getUserName(),
	        userProfile.getFirstName(),
	        userProfile.getLastName(),
	        userProfile.getEmail(),
	        userProfile.getAge(),
	        currentTime,
	        currentTime
	    );

	    if (rows == 1) {
	        return userProfile;
	    } else {
	        throw new UserRegisterException("Failed to save user profile");
	    }
	}

//	public UserProfile createImagesId(UserProfile userProfile) {
//		if (userProfile.getImagesId() != null)
//			return userProfile;
//
//		userProfile.setImagesId(generateProfileImagesId());
//		String query = """
//				UPDATE user_profiles SET images_id = ?
//				WHERE user_name = ?;
//				""";
//		try {
//			int rows = jdbcTemplate.update(query, userProfile.getImagesId(), userProfile.getUserName());
//			if (rows != 1) {
//				throw new UserProfileUpdateException("could not update profile image");
//			} else {
//				return userProfile;
//			}
//		} catch (RuntimeException e) {
//			throw new UserProfileUpdateException("could not update profile image");
//		}
//	}

	public UserProfile findUserProfileByUserId(String userId) {
		String query = """
				SELECT user_id, user_name, first_name, last_name, email, age
				FROM user_profiles WHERE user_id = ?
				""";
		try {
			UserProfile userProfile = jdbcTemplate.queryForObject(query, new UserProfileRowMapper(), userId);
			return userProfile;
		} catch (RuntimeException e) {
			throw new UserNotFoundException("error while fetching user profile ");
		}

	}
	
	public UserProfile findUserProfileByUserName(String userName) {
		String query = """
				SELECT user_id, user_name, first_name, last_name, email, age
				FROM user_profiles WHERE user_name = ?
				""";
		
		try {
			UserProfile userProfile = jdbcTemplate.queryForObject(query, new UserProfileRowMapper(), userName);
			return userProfile;
		} catch (RuntimeException e) {
			throw new UserNotFoundException("error while fetching user profile ");
		}

	}

}
