package mediahub.stream_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import mediahub.stream_service.configuration.ServiceConfiguration;

@Service
public class MinIOService {
	
	@Autowired
	ServiceConfiguration configuration;
	private String MinIOHostUrl;
	private String bucket;
	private String streamFolderStorage;
	
	@PostConstruct
	public void init() {
		this.MinIOHostUrl = configuration.getMinIOHostUrl();
		this.bucket = configuration.getBucket();
		this.streamFolderStorage = configuration.getStreamFolderStorage();
	}
	
	public String generateUrl(String file) {
		String url = String.format("%s/%s/%s/%s", MinIOHostUrl,bucket,streamFolderStorage,file);
		return url;
		
	}
	
	

}
