package uploadVideos.mediahub.uploadVideos.model;

import java.sql.Timestamp;

public class Video {
	private String id;
	private String title;
	private String description;
	private Double duration;
	private Timestamp uploadTime;
	private String uploaderId;
	private String uploaderFirstName;
	private String uploaderLastName;
	
	

	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public Double getDuration() {
		return duration;
	}
	public void setDuration(Double duration) {
		this.duration = duration;
	}
	public Timestamp getUploadTime() {
		return uploadTime;
	}
	public void setUploadTime(Timestamp uploadTime) {
		this.uploadTime = uploadTime;
	}
	public String getUploaderId() {
		return uploaderId;
	}
	public void setUploaderId(String uploaderId) {
		this.uploaderId = uploaderId;
	}
	public String getUploaderFirstName() {
		return uploaderFirstName;
	}
	public void setUploaderFirstName(String uploaderFirstName) {
		this.uploaderFirstName = uploaderFirstName;
	}
	public String getUploaderLastName() {
		return uploaderLastName;
	}
	public void setUploaderLastName(String uploaderLastName) {
		this.uploaderLastName = uploaderLastName;
	}
	
	



}