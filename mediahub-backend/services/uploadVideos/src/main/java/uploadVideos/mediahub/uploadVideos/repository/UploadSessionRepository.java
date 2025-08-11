package uploadVideos.mediahub.uploadVideos.repository;

import java.nio.file.Path;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import uploadVideos.mediahub.uploadVideos.model.UploadSession;
import uploadVideos.mediahub.uploadVideos.model.UploadStatus;

@Repository
public class UploadSessionRepository {

	@Autowired
	private RedisTemplate redisTemplate;

	private final String tableName = "UploadSession";
	
	private String generateUploadId() {
		return "upload_session_"+UUID.randomUUID().toString();
	}

	public UploadSession save (UploadSession session)
	{
		if(session.getUploadId() == null) {
		session.setUploadId(generateUploadId());
		session.setUploadTime(Timestamp.valueOf(LocalDateTime.now()));
		}
		
		redisTemplate.opsForHash().put(tableName, session.getUploadId(), session);
		return session;
	}


	public UploadSession getUploadSessionById(String uploadId) {
		return (UploadSession) redisTemplate.opsForHash().get(tableName, uploadId);
	}

	public UploadSession updateChuncks(String uploadId, int chunkIndex) {
		UploadSession uploadSession = getUploadSessionById(uploadId);
		uploadSession.setReceivedChunks(uploadSession.getReceivedChunks() + 1);
		save(uploadSession);
		return uploadSession;
	}



}
