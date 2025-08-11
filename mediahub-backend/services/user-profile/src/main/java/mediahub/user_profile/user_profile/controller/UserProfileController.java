package mediahub.user_profile.user_profile.controller;

import java.io.IOException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import mediahub.dto.ApiResponse;
import mediahub.dto.UserProfileResponse;
import mediahub.user_profile.user_profile.exception.UnAuthorizedException;
import mediahub.user_profile.user_profile.service.UserProfileService;
@RestController
@RequestMapping("/profile")
public class UserProfileController {
	
	
	@Autowired
	UserProfileService userProfileService;
	
	@GetMapping("/test")
	public String test(@RequestHeader Map<String, String> headers) {
		System.out.println(headers);
		return headers.toString();
	}
	
	@GetMapping
	public ResponseEntity<ApiResponse<UserProfileResponse>> getUserProfile(@RequestHeader Map<String, String> headers){
		if(!headers.containsKey("x-user-id") || !headers.containsKey("x-user-email") || !headers.containsKey("x-user-role")) {
			throw new UnAuthorizedException("you are unauth please login");
		}
		String userId = headers.get("x-user-id");
		String userEmail = headers.get("x-user-email");
		String role = headers.get("x-user-role");
		if(userId == null || userEmail == null || role == null) {
			throw new UnAuthorizedException("you are unauth please login");
		}
		UserProfileResponse data = userProfileService.getUserProfileByUserId(userId);
		ApiResponse<UserProfileResponse> response = new ApiResponse<UserProfileResponse>();
		response.setData(data);
		response.setSuccess(true);
		return new ResponseEntity<>(response,HttpStatus.OK);
	}
	
	@GetMapping("/id/{userId}")
	public ResponseEntity<ApiResponse<UserProfileResponse>> getUserProfileByUserId(@PathVariable("userId") String userId){
		UserProfileResponse data = userProfileService.getUserProfileByUserId(userId);
		ApiResponse<UserProfileResponse> response = new ApiResponse<UserProfileResponse>();
		response.setData(data);
		response.setSuccess(true);
		return new ResponseEntity<>(response,HttpStatus.OK);
	}
	
	@GetMapping("/{userName}")
	public ResponseEntity<ApiResponse<UserProfileResponse>> getUserProfileByUserName(@PathVariable("userName") String userName){
		UserProfileResponse data = userProfileService.getUserProfileByUserName(userName);
		ApiResponse<UserProfileResponse> response = new ApiResponse<UserProfileResponse>();
		response.setData(data);
		response.setSuccess(true);
		return new ResponseEntity<>(response,HttpStatus.OK);
	}

	@PostMapping("/update-profile-image")
	public ResponseEntity<Void> updateProfileImage(@RequestHeader Map<String, String> headers,
			@RequestParam("profile-image") MultipartFile profileImage) throws IOException, InterruptedException {
		String userId = headers.get("x-user-id");
		if(userId == null) {
			throw new UnAuthorizedException("please login");
		}
		userProfileService.updateProfileImage(profileImage, userId);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}
	
	@PostMapping("/update-cover-image")
	public ResponseEntity<Void> updateCoverImage(@RequestHeader Map<String, String> headers,
			@RequestParam("cover-image") MultipartFile coverImage) throws IOException, InterruptedException {
		String userId = headers.get("x-user-id");
		if(userId == null) {
			throw new UnAuthorizedException("please login");
		}
		userProfileService.updateCoverImage(coverImage, userId);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}
	
	
 
}
