package mediahub.user_auth.user_auth.controller;

import jakarta.validation.Valid;
import mediahub.user_auth.user_auth.model.Role;
import mediahub.user_auth.user_auth.model.User;
import mediahub.user_auth.user_auth.repository.UserRepository;
import mediahub.user_auth.user_auth.request.LoginRequest;
import mediahub.user_auth.user_auth.request.SignupRequest;
import mediahub.user_auth.user_auth.response.MessageResponse;
import mediahub.user_auth.user_auth.response.UserInfoResponse;
import mediahub.user_auth.user_auth.security.JwtUtils;
import mediahub.user_auth.user_auth.service.AuthService;
import mediahub.user_auth.user_auth.service.UserDetailsImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
	AuthService authService;

	@PostMapping("/signin")
	public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
		ResponseCookie jwtCookie;
		try {
			jwtCookie = authService.signIn(loginRequest);

		} catch (AuthenticationException exception) {
			Map<String, Object> map = new HashMap<>();
			map.put("message", exception.getMessage());
			map.put("status", false);
			return new ResponseEntity<Object>(map, HttpStatus.NOT_FOUND);
		}

		MessageResponse messageResponse = new MessageResponse("user logged in successfully");

		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, jwtCookie.toString()).body(messageResponse);
	}

	@PostMapping("/signup")
	public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
		authService.signUp(signUpRequest);
		return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
	}

//	@GetMapping("/username")
//	public String currentUserName(Authentication authentication) {
//		System.out.println("user name");
//		if (authentication != null)
//			return authentication.getName();
//		else
//			return "";
//	}

//	@GetMapping("/user")
//	public ResponseEntity<?> getUserDetails(Authentication authentication) {
//		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
//
//		List<String> roles = userDetails.getAuthorities().stream().map(item -> item.getAuthority())
//				.collect(Collectors.toList());
//
//		UserInfoResponse response = new UserInfoResponse(userDetails.getUserId(), userDetails.getUsername(), roles);
//
//		return ResponseEntity.ok().body(response);
//	}

	@PostMapping("/signout")
	public ResponseEntity<?> signoutUser() {
		ResponseCookie cookie = authService.signout();
		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString())
				.body(new MessageResponse("You've been signed out!"));
	}
}
