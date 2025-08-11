package store.mediaHub.storeVideos.service;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import mediahub.dto.FetchUserInfoRespone;
import mediahub.dto.ProcessVideoDTO;
import store.mediaHub.storeVideos.client.UserProfileClient;
import store.mediaHub.storeVideos.model.Video;
import store.mediaHub.storeVideos.repository.VideoRepository;

@Service
public class FetchUserInfoService {
	

	
	@Autowired
	private VideoRepository videoRepository;
	
	@Autowired
	private UserProfileClient userProfileClient;
	
	
	public void run(Video video,ProcessVideoDTO processVideoDTO, Path videoPath) throws Exception{
		ResponseEntity<FetchUserInfoRespone> fetchUserInfoRespone = userProfileClient.fecthUserInfo(processVideoDTO.getUploaderId());
		if(fetchUserInfoRespone.getStatusCode()==HttpStatus.OK) {
			video.setUploaderFirstName(fetchUserInfoRespone.getBody().getFirstName());
			video.setUploaderLastName(fetchUserInfoRespone.getBody().getLastName());
			video.setUploaderUserName(fetchUserInfoRespone.getBody().getUserName());
			System.out.println(video.getUploaderUserName() + " userName");
			videoRepository.updateUploaderInfo(video);
		}
		else {
			throw new RuntimeException("error while fetching user info");
		}
	}

}
