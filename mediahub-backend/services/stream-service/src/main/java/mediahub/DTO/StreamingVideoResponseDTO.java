package mediahub.DTO;

public class StreamingVideoResponseDTO {
	private String id;
	private String title;
	private String description;
	private String UploaderUserName;
	private String uploaderFirstName;
	private String uploaderLastName;
	private String videoUrl;
	private String posterUrl;
	private String thumbnailsUrl;
	private String uploaderAvatar;
	private String uploadTime;
	private String duration;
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
	public String getUploaderUserName() {
		return UploaderUserName;
	}
	public void setUploaderUserName(String uploaderUserName) {
		UploaderUserName = uploaderUserName;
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
	public String getVideoUrl() {
		return videoUrl;
	}
	public void setVideoUrl(String videoUrl) {
		this.videoUrl = videoUrl;
	}
	public String getPosterUrl() {
		return posterUrl;
	}
	public void setPosterUrl(String posterUrl) {
		this.posterUrl = posterUrl;
	}
	
	public String getThumbnailsUrl() {
		return thumbnailsUrl;
	}
	public void setThumbnailsUrl(String thumbnailsUrl) {
		this.thumbnailsUrl = thumbnailsUrl;
	}
	public String getUploaderAvatar() {
		return uploaderAvatar;
	}
	public void setUploaderAvatar(String uploaderAvatar) {
		this.uploaderAvatar = uploaderAvatar;
	}
	

	public String getUploadTime() {
		return uploadTime;
	}
	public void setUploadTime(String uploadTime) {
		this.uploadTime = uploadTime;
	}
	public String getDuration() {
		return duration;
	}
	public void setDuration(String duration) {
		this.duration = duration;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	
	
	
	
	
	

}
