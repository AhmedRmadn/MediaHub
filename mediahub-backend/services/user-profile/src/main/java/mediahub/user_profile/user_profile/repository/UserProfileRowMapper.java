package mediahub.user_profile.user_profile.repository;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import mediahub.user_profile.user_profile.model.UserProfile;

public class UserProfileRowMapper implements RowMapper<UserProfile>{

	@Override
	public UserProfile mapRow(ResultSet rs, int rowNum) throws SQLException {
	    UserProfile userProfile = new UserProfile();

	    userProfile.setUserId(rs.getString("user_id"));
	    userProfile.setUserName(rs.getString("user_name"));
	    userProfile.setFirstName(rs.getString("first_name"));
	    userProfile.setLastName(rs.getString("last_name"));
	    userProfile.setEmail(rs.getString("email"));
	    int age = rs.getInt("age");
	    userProfile.setAge(rs.wasNull() ? null : age);


	    return userProfile;
	}


}
