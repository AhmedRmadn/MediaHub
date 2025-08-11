package uploadVideos.mediahub.uploadVideos.model;

import java.io.Serializable;
import java.sql.Timestamp;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;


@RedisHash("UploadSession")
public class UploadSession implements Serializable{

	@Id
	private String uploadId;
	private String uploaderId;
	private int totalChunks;
	private int receivedChunks;
	private Timestamp uploadTime;
	private UploadStatus status;
	private String title;
	private String description;
	private boolean hasPoster;
	
	

	public UploadSession() {
	}

	public String getUploadId() {
		return uploadId;
	}

	public void setUploadId(String uploadId) {
		this.uploadId = uploadId;
	}

	public int getTotalChunks() {
		return totalChunks;
	}

	public void setTotalChunks(int totalChunks) {
		this.totalChunks = totalChunks;
	}

	public int getReceivedChunks() {
		return receivedChunks;
	}

	public void setReceivedChunks(int receivedChunks) {
		this.receivedChunks = receivedChunks;
	}



	public UploadStatus getStatus() {
		return status;
	}

	public void setStatus(UploadStatus status) {
		this.status = status;
	}

	public String getUploaderId() {
		return uploaderId;
	}

	public void setUploaderId(String uploaderId) {
		this.uploaderId = uploaderId;
	}

	public Timestamp getUploadTime() {
		return uploadTime;
	}

	public void setUploadTime(Timestamp uploadTime) {
		this.uploadTime = uploadTime;
	}


	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isHasPoster() {
		return hasPoster;
	}

	public void setHasPoster(boolean hasPoster) {
		this.hasPoster = hasPoster;
	}
	
	
	
	


	
	
	

}
