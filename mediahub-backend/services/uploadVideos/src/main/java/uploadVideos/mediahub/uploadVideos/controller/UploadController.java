package uploadVideos.mediahub.uploadVideos.controller;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import mediahub.dto.InitUploadRequest;
import uploadVideos.mediahub.uploadVideos.exception.UnAuthorizedException;
import uploadVideos.mediahub.uploadVideos.model.UploadSession;
import uploadVideos.mediahub.uploadVideos.service.UploadService;

@RestController
@RequestMapping("/mediahub")
public class UploadController {

	@Autowired
	UploadService uploadService;

	@PostMapping("/init-upload")
	public ResponseEntity<UploadSession> initUpload(@RequestHeader Map<String, String> headers , @RequestBody InitUploadRequest initUpload) throws IOException {
		String userId = headers.get("x-user-id");
		if(userId == null) {
			throw new UnAuthorizedException("please login");
		}
		UploadSession uploadSession = uploadService.initUpload(initUpload, userId);
		return ResponseEntity.status(HttpStatus.CREATED).body(uploadSession);
	}
	
	@PostMapping("/upload-poster")
	public ResponseEntity<UploadSession> uploadPoster(@RequestHeader Map<String, String> headers ,@RequestParam("uploadSessionId") String uploadSessionId,
			@RequestParam("poster") MultipartFile poster) throws IOException, InterruptedException {
		String userId = headers.get("x-user-id");
		if(userId == null) {
			throw new UnAuthorizedException("please login");
		}
		UploadSession uploadSession = uploadService.uploadPoster(uploadSessionId, poster, userId);
		return ResponseEntity.ok(uploadSession);
	}

	@PostMapping("/upload-chunk")
	public ResponseEntity<UploadSession> uploadChunk(@RequestHeader Map<String, String> headers ,@RequestParam("uploadSessionId") String uploadSessionId,
			@RequestParam("chunkIndex") int chunkIndex, @RequestParam("totalChunks") int totalChunks,
			@RequestParam("chunk") MultipartFile chunk) throws IOException, InterruptedException {
		String userId = headers.get("x-user-id");
		if(userId == null) {
			throw new UnAuthorizedException("please login");
		}
		UploadSession uploadSession = uploadService.uploadChunk(uploadSessionId, chunkIndex, totalChunks, chunk);
		return ResponseEntity.ok(uploadSession);
	}
	
	@GetMapping("/test")
	public String test(@RequestHeader Map<String, String> headers) {
		System.out.println(headers);
		return headers.toString();
	}

}
