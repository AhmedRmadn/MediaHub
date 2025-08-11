package store.mediaHub.storeVideos.service;

import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.minio.MinioClient;
import jakarta.annotation.PostConstruct;
import mediahub.dto.ProcessVideoDTO;
import store.mediaHub.storeVideos.Factory.ResolutionFactory;
import store.mediaHub.storeVideos.configuration.ServiceConfiguration;
import store.mediaHub.storeVideos.model.Video;
import io.minio.DownloadObjectArgs;
import io.minio.UploadObjectArgs;

@Service
public class GeneratePosterService {
	@Autowired
	MinioClient minioClient;

	@Autowired
	ServiceConfiguration configuration;

	@Value("${minio.bucket}")
	private String bucket;

	private String streamFolderStorage;
	
	private String dir = "poster";
	
	private String uploadFolderStorage;
	
	private String scriptGeneratePoster;
	private String scriptStandardizePoster;
	
	
	String bashPath = "C:\\Program Files\\Git\\bin\\bash.exe";


	@PostConstruct
	public void init() {
		this.streamFolderStorage = configuration.getStreamFolderStorage();
		uploadFolderStorage = configuration.getUploadFolderStorage();
		scriptGeneratePoster = Paths.get(configuration.getScriptGeneratePoster()).toAbsolutePath().toString();
		scriptStandardizePoster = Paths.get(configuration.getScriptStandardizePoster()).toAbsolutePath().toString();
	}
	public void run(Video video,ProcessVideoDTO processVideoDTO, Path videoPath) throws Exception{
		System.out.println("start poster creation");
		if(processVideoDTO.isHasPoster()) {
			standardizePoster(video, processVideoDTO, videoPath);
		}
		else {
			generatePoster(video, processVideoDTO, videoPath);
		}
		System.out.println("end poster creation");
	}
	
	private void standardizePoster(Video video, ProcessVideoDTO processVideoDTO, Path videoPath) throws Exception {
	    // MinIO path to the uploaded poster
	    String minioPosterPath = String.format("%s/%s/poster/poster",
	            uploadFolderStorage, processVideoDTO.getUploadId());

		Path tmpDir = Paths.get("poster").resolve(video.getId());
		java.nio.file.Files.createDirectories(tmpDir);
	    // Temporary local files for processing
	    Path tempOriginalPoster = tmpDir.resolve("poster_original.jpg");
	    Path tempVideoPoster = tmpDir.resolve("video_poster.jpg");
	    Path tempPreviewPoster = tmpDir.resolve("preview_poster.jpg");
	    // 1️⃣ Download the original poster from MinIO
	    minioClient.downloadObject(
	        DownloadObjectArgs.builder()
	            .bucket(bucket)
	            .object(minioPosterPath)
	            .filename(tempOriginalPoster.toString())
	            .build()
	    );

	    // 2️⃣ Standardize poster (720x1280)
	    ProcessBuilder pb720 = new ProcessBuilder(
	    		bashPath, scriptStandardizePoster,
	            tempOriginalPoster.toString(),
	            tempVideoPoster.toString(),
	            "1280", "720"
	            
	    );
	    pb720.inheritIO();
	    if (pb720.start().waitFor() != 0) {
	        throw new RuntimeException("Failed to standardize poster to 720x1280");
	    }

	    // 3️⃣ Standardize preview poster (360x640)
	    ProcessBuilder pb360 = new ProcessBuilder(
	    		bashPath, scriptStandardizePoster,
	            tempOriginalPoster.toString(),
	            tempPreviewPoster.toString(),
	            "640", "360"
	            
	    );
	    pb360.inheritIO();
	    if (pb360.start().waitFor() != 0) {
	        throw new RuntimeException("Failed to standardize poster to 360x640");
	    }

	    // 4️⃣ Upload posters to MinIO under the stream folder
	    String streamPosterPath = generateStreamKeyPoster(video) + "/video_poster.jpg";
	    String streamPreviewPath = generateStreamKeyPoster(video) + "/preview_poster.jpg";

	    minioClient.uploadObject(
	        UploadObjectArgs.builder()
	            .bucket(bucket)
	            .object(streamPosterPath)
	            .filename(tempVideoPoster.toString())
	            .build()
	    );

	    minioClient.uploadObject(
	        UploadObjectArgs.builder()
	            .bucket(bucket)
	            .object(streamPreviewPath)
	            .filename(tempPreviewPoster.toString())
	            .build()
	    );

	    // 5️⃣ Cleanup temp files
	    java.nio.file.Files.deleteIfExists(tempOriginalPoster);
	    java.nio.file.Files.deleteIfExists(tempVideoPoster);
	    java.nio.file.Files.deleteIfExists(tempPreviewPoster);
	}

	
	public void generatePoster(Video video,ProcessVideoDTO processVideoDTO, Path videoPath) throws Exception{
	    
		Path tmpDir = Paths.get("poster").resolve(video.getId());
		java.nio.file.Files.createDirectories(tmpDir);
		
	    Path tempPreviewPoster = tmpDir.resolve("preview_poster.jpg");
	    
	    ProcessBuilder posteCommand = new ProcessBuilder(
	    		bashPath, scriptGeneratePoster,
	    		videoPath.resolve("video.mp4").toString(),
	    		tempPreviewPoster.toString()
	    );
	    posteCommand.inheritIO();
	    if (posteCommand.start().waitFor() != 0) {
	        throw new RuntimeException("Failed to generate poster");
	    }
	    
	    String streamPreviewPath = generateStreamKeyPoster(video) + "/preview_poster.jpg";
	    
	    minioClient.uploadObject(
		        UploadObjectArgs.builder()
		            .bucket(bucket)
		            .object(streamPreviewPath)
		            .filename(tempPreviewPoster.toString())
		            .build()
		    );
	    java.nio.file.Files.deleteIfExists(tempPreviewPoster);
		
	}
	
	private String generateStreamKeyPoster(Video video) {
		return streamFolderStorage + "/" + video.getId()+"/" + dir;
		
	}
	
}


