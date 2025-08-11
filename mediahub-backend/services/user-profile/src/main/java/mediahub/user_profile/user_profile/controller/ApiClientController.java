package mediahub.user_profile.user_profile.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import mediahub.dto.FetchUserInfoRespone;
import mediahub.user_profile.user_profile.request.SignupRequest;
import mediahub.user_profile.user_profile.service.UserProfileService;

@RestController
@RequestMapping("/api")
public class ApiClientController {

	@Autowired
	UserProfileService userProfileService;

	@PostMapping("/register")
	public ResponseEntity<Void> registerUser(@Valid @RequestBody SignupRequest signupRequest) {
		userProfileService.createUserProfile(signupRequest);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}
	
	 @GetMapping("user/{userId}")
	 ResponseEntity<FetchUserInfoRespone> registerUser(@PathVariable("userId") String userId){
		 FetchUserInfoRespone fetchUserInfoRespone = userProfileService.fetchNameOfUser(userId);
		 return new ResponseEntity<FetchUserInfoRespone>(fetchUserInfoRespone,HttpStatus.OK);
	 }

}
