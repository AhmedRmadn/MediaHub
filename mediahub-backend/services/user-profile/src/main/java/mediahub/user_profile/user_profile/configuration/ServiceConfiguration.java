package mediahub.user_profile.user_profile.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("user-profile")
public class ServiceConfiguration {
	
	private String userFolderStorage;
	private String MinIOHostUrl;
	private String bucket;
	
	
	public String getUserFolderStorage() {
		return userFolderStorage;
	}
	
	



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





	public void setUserFolderStorage(String userFolderStorage) {
		this.userFolderStorage = userFolderStorage;
	}



}
