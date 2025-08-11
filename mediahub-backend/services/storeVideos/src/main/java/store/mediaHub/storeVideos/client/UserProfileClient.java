package store.mediaHub.storeVideos.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import mediahub.dto.FetchUserInfoRespone;

@FeignClient(name = "user-profile")
public interface UserProfileClient {

    @GetMapping("api/user/{userId}")
    ResponseEntity<FetchUserInfoRespone> fecthUserInfo(@PathVariable("userId")String userId);
}