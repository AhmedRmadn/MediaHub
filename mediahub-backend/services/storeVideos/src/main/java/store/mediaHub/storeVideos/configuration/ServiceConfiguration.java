package store.mediaHub.storeVideos.configuration;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("store-service")
public class ServiceConfiguration {

	private String scriptHLS;
	private String scriptMaster;
	private String scriptVideoResolution;
	private String scriptThumbnails;
	private String scriptGeneratePoster;
	private String scriptStandardizePoster;

	
	private String uploadFolderStorage;
	private String streamFolderStorage;
	private String scriptGeneratePreview;

	public String getScriptHLS() {
		return scriptHLS;
	}

	public void setScriptHLS(String scriptHLS) {
		this.scriptHLS = scriptHLS;
	}

	public String getScriptMaster() {
		return scriptMaster;
	}

	public void setScriptMaster(String scriptMaster) {
		this.scriptMaster = scriptMaster;
	}

	public String getScriptVideoResolution() {
		return scriptVideoResolution;
	}

	public void setScriptVideoResolution(String scriptVideoResolution) {
		this.scriptVideoResolution = scriptVideoResolution;
	}
	

	public String getScriptThumbnails() {
		return scriptThumbnails;
	}

	public void setScriptThumbnails(String scriptThumbnails) {
		this.scriptThumbnails = scriptThumbnails;
	}

	public String getUploadFolderStorage() {
		return uploadFolderStorage;
	}

	public void setUploadFolderStorage(String uploadFolderStorage) {
		this.uploadFolderStorage = uploadFolderStorage;
	}

	public String getStreamFolderStorage() {
		return streamFolderStorage;
	}

	public void setStreamFolderStorage(String streamFolderStorage) {
		this.streamFolderStorage = streamFolderStorage;
	}

	public String getScriptGeneratePoster() {
		return scriptGeneratePoster;
	}

	public void setScriptGeneratePoster(String scriptGeneratePoster) {
		this.scriptGeneratePoster = scriptGeneratePoster;
	}

	public String getScriptStandardizePoster() {
		return scriptStandardizePoster;
	}

	public void setScriptStandardizePoster(String scriptStandardizePoster) {
		this.scriptStandardizePoster = scriptStandardizePoster;
	}

	public String getScriptGeneratePreview() {
		return scriptGeneratePreview;
	}

	public void setScriptGeneratePreview(String scriptGeneratePreview) {
		this.scriptGeneratePreview = scriptGeneratePreview;
	}
	

}