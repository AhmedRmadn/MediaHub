package store.mediaHub.storeVideos.model;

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
	private String uploaderUserName;
	private Integer width;
	private Integer height;
	private boolean hasPoster;
	
	// Constructors
	public Video() {
	}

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

	public String getUploaderUserName() {
		return uploaderUserName;
	}

	public void setUploaderUserName(String uploaderUserName) {
		this.uploaderUserName = uploaderUserName;
	}

	public Integer getWidth() {
		return width;
	}

	public void setWidth(Integer width) {
		this.width = width;
	}

	public Integer getHeight() {
		return height;
	}

	public void setHeight(Integer height) {
		this.height = height;
	}

	public boolean isHasPoster() {
		return hasPoster;
	}

	public void setHasPoster(boolean hasPoster) {
		this.hasPoster = hasPoster;
	}
	
	
	
	
	
	



}