package mediahub.user_auth.user_auth.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import mediahub.user_auth.user_auth.request.SignupRequest;

@FeignClient(name = "user-profile")
public interface UserProfileClient {

    @PostMapping("api/register")
    ResponseEntity<Void> registerUser(@RequestBody SignupRequest signupRequest);
}