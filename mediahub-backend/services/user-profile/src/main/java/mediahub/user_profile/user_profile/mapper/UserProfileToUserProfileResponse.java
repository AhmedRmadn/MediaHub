package mediahub.user_profile.user_profile.mapper;

import org.springframework.stereotype.Component;

import mediahub.dto.UserProfileResponse;
import mediahub.user_profile.user_profile.model.UserProfile;

@Component
public class UserProfileToUserProfileResponse {
	
	public UserProfileResponse mapper(UserProfile userProfile) {
		UserProfileResponse userProfileResponse = new UserProfileResponse();
		userProfileResponse.setUserId(userProfile.getUserId());
		userProfileResponse.setUserName(userProfile.getUserName());
		userProfileResponse.setEmail(userProfile.getEmail());
		userProfileResponse.setAge(userProfile.getAge());
		userProfileResponse.setFirstName(userProfile.getFirstName());
		userProfileResponse.setLastName(userProfile.getLastName());
		return userProfileResponse;
	}

}
