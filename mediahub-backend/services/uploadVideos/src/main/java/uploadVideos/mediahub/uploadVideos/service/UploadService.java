package uploadVideos.mediahub.uploadVideos.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import jakarta.annotation.PostConstruct;
import mediahub.dto.InitUploadRequest;
import mediahub.dto.ProcessVideoDTO;
import uploadVideos.mediahub.uploadVideos.configuration.RabbitMQConfig;
import uploadVideos.mediahub.uploadVideos.configuration.ServiceConfiguration;
import uploadVideos.mediahub.uploadVideos.exception.MinIOException;
import uploadVideos.mediahub.uploadVideos.model.UploadSession;
import uploadVideos.mediahub.uploadVideos.model.UploadStatus;
import uploadVideos.mediahub.uploadVideos.repository.UploadSessionRepository;

@Service
public class UploadService {

	@Autowired
	private UploadSessionRepository uploadSessionRepository;

	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Autowired
	private ServiceConfiguration configuration;

	@Autowired
	private MinioClient minioClient;

	@Value("${minio.bucket}")
	private String storageBucket;

	private String uploadFolderStorage;
	
	@Autowired
	private ChunkTrackerService chunkTrackerService;

	@PostConstruct
	public void init() {
		uploadFolderStorage = configuration.getUploadFolderStorage();
	}

	public UploadSession initUpload(InitUploadRequest initUpload, String userId) throws IOException {
		UploadSession uploadSession = new UploadSession();
		uploadSession.setUploaderId(userId);
		uploadSession.setTotalChunks(initUpload.getTotalChunks());
		uploadSession.setReceivedChunks(0);
		uploadSession.setStatus(UploadStatus.uploading);
		uploadSession.setTitle(initUpload.getTitle());
		uploadSession.setDescription(initUpload.getDescription());
		uploadSession = uploadSessionRepository.save(uploadSession);
		return uploadSession;
		
	}
	
	private String generateUploadStorageKeyChunks(String uploadSessionId) {
		return uploadFolderStorage + "/" + uploadSessionId + "/chunks/";
	}

	public UploadSession uploadChunk(String uploadSessionId, int chunkIndex, int totalChunks, MultipartFile chunk)
			 {
		UploadSession uploadSession = uploadSessionRepository.getUploadSessionById(uploadSessionId);
		
		if(chunkTrackerService.isChunkReceived(uploadSessionId, chunkIndex)) {
			return uploadSession;
		}
		
		String objectStorage = generateUploadStorageKeyChunks(uploadSessionId) + chunkIndex;
		try {
		minioClient.putObject(PutObjectArgs.builder().bucket(storageBucket).object(objectStorage)
				.stream(chunk.getInputStream(), chunk.getSize(), -1).contentType(chunk.getContentType()).build());
		}
		catch (Exception e) {
			throw new MinIOException("Failed to upload chunk " + chunkIndex + " for session " + uploadSessionId, e);
		}
		uploadSession = uploadSessionRepository.updateChuncks(uploadSessionId, chunkIndex);
		chunkTrackerService.markChunkReceived(uploadSessionId, chunkIndex);
		
		if (chunkIndex == totalChunks - 1) {
			sendToStoreService(uploadSession);
		}
		
		return uploadSession;

	}
	
	private String generateUploadStorageKeyPoster(String uploadSessionId) {
		return uploadFolderStorage + "/" + uploadSessionId + "/poster/";
	}
	
	public UploadSession uploadPoster(String uploadSessionId, MultipartFile poster, String userId) {
		UploadSession uploadSession = uploadSessionRepository.getUploadSessionById(uploadSessionId);
		String objectStorage = generateUploadStorageKeyPoster(uploadSessionId) + "poster";
		try {
		minioClient.putObject(PutObjectArgs.builder().bucket(storageBucket).object(objectStorage)
				.stream(poster.getInputStream(), poster.getSize(), -1).contentType(poster.getContentType()).build());
		}
		catch (Exception e) {
			throw new MinIOException("Failed to upload poster for session " + uploadSessionId, e);
		}
		uploadSession.setHasPoster(true);
		uploadSessionRepository.save(uploadSession);
		return uploadSession;
	}
	

	private void sendToStoreService(UploadSession uploadSession) {
		ProcessVideoDTO processVideoDTO = new ProcessVideoDTO();
		processVideoDTO.setUploadId(uploadSession.getUploadId());
		processVideoDTO.setUploaderId(uploadSession.getUploaderId());
		processVideoDTO.setTotalChunks(uploadSession.getTotalChunks());
		processVideoDTO.setUploadTime(uploadSession.getUploadTime());
		processVideoDTO.setTitle(uploadSession.getTitle());
		processVideoDTO.setDescription(uploadSession.getDescription());
		processVideoDTO.setHasPoster(uploadSession.isHasPoster());

		rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, processVideoDTO);

	}



}
