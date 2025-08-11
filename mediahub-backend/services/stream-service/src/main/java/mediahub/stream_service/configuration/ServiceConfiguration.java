package mediahub.stream_service.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("stream-service")
public class ServiceConfiguration {
	
	private String MinIOHostUrl;
	private String bucket;
	private String streamFolderStorage;
	private String userFolderStorage;
	
	public String getMinIOHostUrl() {
		return MinIOHostUrl;
	}
	public void setMinIOHostUrl(String minIOHostUrl) {
		MinIOHostUrl = minIOHostUrl;
	}
	public String getBucket() {
		return bucket;
	}
	public void setBucket(String bucket) {
		this.bucket = bucket;
	}
	public String getStreamFolderStorage() {
		return streamFolderStorage;
	}
	public void setStreamFolderStorage(String streamFolderStorage) {
		this.streamFolderStorage = streamFolderStorage;
	}
	public String getUserFolderStorage() {
		return userFolderStorage;
	}
	public void setUserFolderStorage(String userFolderStorage) {
		this.userFolderStorage = userFolderStorage;
	}
	
	
	

	
	


	
	

}
