package mediahub.user_auth.user_auth.service;

import java.util.HashMap;
import java.util.Map;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import feign.FeignException;
import mediahub.user_auth.user_auth.client.UserProfileClient;
import mediahub.user_auth.user_auth.exception.UserRegisterException;
import mediahub.user_auth.user_auth.model.Role;
import mediahub.user_auth.user_auth.model.User;
import mediahub.user_auth.user_auth.repository.UserRepository;
import mediahub.user_auth.user_auth.request.LoginRequest;
import mediahub.user_auth.user_auth.request.SignupRequest;
import mediahub.user_auth.user_auth.response.MessageResponse;
import mediahub.user_auth.user_auth.security.JwtUtils;

@Service
public class AuthService {

	@Autowired
	private JwtUtils jwtUtils;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	UserRepository userRepository;

	@Autowired
	PasswordEncoder encoder;

	@Autowired
	private UserProfileClient userProfileClient;

	public ResponseCookie signIn(LoginRequest loginRequest) throws AuthenticationException {
		Authentication authentication;

		authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

		SecurityContextHolder.getContext().setAuthentication(authentication);

		//UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findByEmail(loginRequest.getEmail());
		ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(user);
		System.out.println(jwtCookie);
		return jwtCookie;

	}

	@Transactional
	public void signUp(SignupRequest signUpRequest) {
		if (userRepository.existsByEmail(signUpRequest.getEmail())) {
			throw new UserRegisterException("Error: Email is already in use!");
		}
		User user = new User();
		user.setEmail(signUpRequest.getEmail());
		user.setPassword(encoder.encode(signUpRequest.getPassword()));
		user.setRole(Role.USER);
		user = userRepository.save(user);
		signUpRequest.setUserId(user.getUserId());
		try {
		userProfileClient.registerUser(signUpRequest);
		}
		catch(FeignException e) {
			System.out.println(e.getMessage());
			throw new UserRegisterException("regiteratin failed please try again later");
		}



	}

	public ResponseCookie signout() {
		ResponseCookie cookie = jwtUtils.getCleanJwtCookie();
		return cookie;
	}

}
