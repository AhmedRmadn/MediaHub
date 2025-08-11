package store.mediaHub.storeVideos.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.minio.MinioClient;
import io.minio.UploadObjectArgs;
import jakarta.annotation.PostConstruct;
import store.mediaHub.storeVideos.configuration.ServiceConfiguration;
import store.mediaHub.storeVideos.model.Video;

@Service
public class GenerateThumbnailsService {
	@Autowired
	MinioClient minioClient;

	@Autowired
	ServiceConfiguration configuration;

	@Value("${minio.bucket}")
	private String bucket;

	private String streamFolderStorage;

	private String scriptThumbnails;

	private String dir = "thumbnails";
	
	String bashPath = "C:\\Program Files\\Git\\bin\\bash.exe";

	@PostConstruct
	public void init() {
		System.out.println(configuration.getScriptThumbnails());
		this.scriptThumbnails = Paths.get(configuration.getScriptThumbnails()).toAbsolutePath().toString();
		this.streamFolderStorage = configuration.getStreamFolderStorage();
		System.out.println(scriptThumbnails);
	}

	public void run(Video video, Path videoPath) throws Exception {
		System.out.println("thumnails started");
		runFfmpegScript(videoPath.resolve(dir).toString(), videoPath.resolve("video.mp4").toString());
		publishOnObjectStorage(video, videoPath.resolve(dir));
	}

	/*
	 * # Input parameters VIDEO_PATH="$1" OUTPUT_DIR="$2"
	 */
	private void runFfmpegScript(String outputPath, String inputPath) throws IOException, InterruptedException {
		
	    ProcessBuilder pb = new ProcessBuilder(
	    		bashPath, scriptThumbnails, inputPath, outputPath
	        );
		pb.inheritIO();
		Process process = pb.start();
		int exitCode = process.waitFor();
		if (exitCode != 0) {
			throw new RuntimeException("FFmpeg process failed with exit code " + exitCode);
		}
	}
	
	private void publishOnObjectStorage(Video video, Path thumb) throws Exception {
	    String streamVideoKey = generateStreamKeyThumb(video);

	    // Upload the VTT file
	    Path thumbnailsVttPath = thumb.resolve("thumbnails.vtt");
	    uploadToMinio(thumbnailsVttPath, streamVideoKey + "/thumbnails.vtt");

	    // Upload all sprite image files (e.g. .jpg or .jpeg)
	    try (Stream<Path> files = Files.list(thumb)) {
	        files.filter(path -> {
	                String name = path.getFileName().toString().toLowerCase();
	                return name.endsWith(".jpg") || name.endsWith(".jpeg");
	            })
	            .forEach(sprite -> {
	                String objectKey = streamVideoKey + "/" + sprite.getFileName().toString();
	                uploadToMinio(sprite, objectKey);
	            });
	    } catch (IOException e) {
	        throw new RuntimeException("Failed to upload sprite images: " + e.getMessage(), e);
	    }
	}

	
	private void uploadToMinio(Path filePath, String objectKey) {
	    String fileName = filePath.getFileName().toString().toLowerCase();
	    String contentType;

	    if (fileName.endsWith(".vtt")) {
	        contentType = "text/vtt"; // Correct MIME type for .vtt
	    } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
	        contentType = "image/jpeg";
	    } else if (fileName.endsWith(".ts")) {
	        contentType = "video/MP2T";
	    } else if (fileName.endsWith(".m3u8")) {
	        contentType = "application/vnd.apple.mpegurl";
	    } else {
	        contentType = "application/octet-stream"; // default fallback
	    }

	    try {
	        minioClient.uploadObject(
	            UploadObjectArgs.builder()
	                .bucket(bucket)
	                .object(objectKey)
	                .filename(filePath.toString())
	                .contentType(contentType)
	                .build()
	        );
	    } catch (Exception e) {
	        System.err.println("Failed to upload " + objectKey + ": " + e.getMessage());
	    }
	}


	private String generateStreamKeyThumb(Video video) {
		return streamFolderStorage + "/" + video.getId()+"/" + dir;
	}

}
