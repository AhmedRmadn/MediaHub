package store.mediaHub.storeVideos.service;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.minio.MinioClient;
import io.minio.UploadObjectArgs;
import jakarta.annotation.PostConstruct;
import mediahub.dto.ProcessVideoDTO;
import store.mediaHub.storeVideos.configuration.ServiceConfiguration;
import store.mediaHub.storeVideos.model.Video;

@Service
public class GeneratePreviewService {
	@Autowired
	MinioClient minioClient;

	@Autowired
	ServiceConfiguration configuration;

	@Value("${minio.bucket}")
	private String bucket;

	private String streamFolderStorage;
	
	private String dir = "preview";
	
	private String scriptGeneratePreview;
	
	String bashPath = "C:\\Program Files\\Git\\bin\\bash.exe";

	
	@PostConstruct
	public void init() {
		this.streamFolderStorage = configuration.getStreamFolderStorage();
		this.scriptGeneratePreview = Paths.get(configuration.getScriptGeneratePreview()).toAbsolutePath().toString();
	}
	
	public void run(Video video,ProcessVideoDTO processVideoDTO, Path videoPath) throws Exception{
		System.out.println("start generating preview");
		generatePreview(video,processVideoDTO,videoPath);
		System.out.println("end generating preview");
	}
	
	private void generatePreview(Video video,ProcessVideoDTO processVideoDTO, Path videoPath) throws Exception{
		Path tmpDir = Paths.get("preview").resolve(video.getId());
		java.nio.file.Files.createDirectories(tmpDir);
		
		Path tempPreview = tmpDir.resolve("preview.mp4");
		
	    ProcessBuilder posteCommand = new ProcessBuilder(
	    		bashPath, scriptGeneratePreview,
	    		videoPath.resolve("video.mp4").toString(),
	    		tempPreview.toString()
	    );
	    posteCommand.inheritIO();
	    if (posteCommand.start().waitFor() != 0) {
	        throw new RuntimeException("Failed to generate preview");
	    }
	    
	    String streamPreviewPath = generateStreamKeyPreview(video) + "/preview.mp4";
	    
	    minioClient.uploadObject(
		        UploadObjectArgs.builder()
		            .bucket(bucket)
		            .object(streamPreviewPath)
		            .filename(tempPreview.toString())
		            .contentType("video/MP4")
		            .build()
		    );
	    java.nio.file.Files.deleteIfExists(tempPreview);
	}
	private String generateStreamKeyPreview(Video video) {
		return streamFolderStorage + "/" + video.getId()+"/" + dir;
		
		
	}

}
