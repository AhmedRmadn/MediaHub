package mediahub.stream_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import mediahub.stream_service.service.StreamService;
import mediahub.DTO.StreamingPreviewResponseDTO;
import mediahub.DTO.StreamingVideoResponseDTO;

@RestController
@RequestMapping("/stream")
public class StreamController {

	@Autowired
	StreamService streamService;
	
	@GetMapping
	public ResponseEntity<List<StreamingPreviewResponseDTO>> getAllVideos() {
		List<StreamingPreviewResponseDTO> videos = streamService.getAll();
		return ResponseEntity.ok(videos);
	}

	@GetMapping("/{videoId}")
	public ResponseEntity<StreamingVideoResponseDTO> getVideoStream(@PathVariable("videoId") String videoId) {
		StreamingVideoResponseDTO streamingVideoResponseDTO = streamService.getVideo(videoId);
		return ResponseEntity.ok(streamingVideoResponseDTO);
	}
	
	@GetMapping("/user/id/{userId}")
	public ResponseEntity<List<StreamingPreviewResponseDTO>> getUserVideosByUserId(@PathVariable("userId") String userId) {
		List<StreamingPreviewResponseDTO> videos = streamService.getUserVideosByUserId(userId);
		return ResponseEntity.ok(videos);
	}
	
	@GetMapping("/user/{userName}")
	public ResponseEntity<List<StreamingPreviewResponseDTO>> getUserVideosByUserName(@PathVariable("userName") String userName) {
		List<StreamingPreviewResponseDTO> videos = streamService.getUserVideosByUserName(userName);
		return ResponseEntity.ok(videos);
	}
	
	
}
