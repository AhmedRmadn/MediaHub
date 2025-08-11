package mediahub.dto;

import java.sql.Timestamp;



public class ProcessVideoDTO {
	
	private String uploadId;
	private String uploaderId;
	private int totalChunks;
	private Timestamp uploadTime;
	private String title;
	private String description;
	private boolean hasPoster;
	
	
	
	public ProcessVideoDTO() {
		
	}

	
	public String getUploadId() {
		return uploadId;
	}
	public void setUploadId(String uploadId) {
		this.uploadId = uploadId;
	}
	public String getUploaderId() {
		return uploaderId;
	}
	public void setUploaderId(String uploaderId) {
		this.uploaderId = uploaderId;
	}
	public int getTotalChunks() {
		return totalChunks;
	}
	public void setTotalChunks(int totalChunks) {
		this.totalChunks = totalChunks;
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


	@Override
	public String toString() {
		return "ProcessVideoDTO [uploadId=" + uploadId + ", uploaderId=" + uploaderId + ", totalChunks=" + totalChunks
				+ ", uploadTime=" + uploadTime + ", title=" + title + ", description=" + description + ", hasPoster="
				+ hasPoster + "]";
	}



	
	
	
	
	
	
	

	
	
	

}
