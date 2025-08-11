package store.mediaHub.storeVideos.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.minio.MinioClient;
import io.minio.UploadObjectArgs;
import jakarta.annotation.PostConstruct;
import store.mediaHub.storeVideos.Factory.ResolutionFactory;
import store.mediaHub.storeVideos.configuration.ServiceConfiguration;
import store.mediaHub.storeVideos.model.Video;

@Service
public class GenerateHLSService {
	@Autowired
	MinioClient minioClient;

	@Autowired
	ServiceConfiguration configuration;

	@Value("${minio.bucket}")
	private String bucket;

	private String streamFolderStorage;
	
	private String dir = "hls";


	@Autowired
	ResolutionFactory resolutionFactory;

	private String scriptHLSPath;
	private String scriptMasterPath;

	@PostConstruct
	public void init() {
		this.streamFolderStorage = configuration.getStreamFolderStorage();
		this.scriptHLSPath = Paths.get(configuration.getScriptHLS()).toAbsolutePath().toString();
		this.scriptMasterPath = Paths.get(configuration.getScriptMaster()).toAbsolutePath().toString();
	}
	
	public void run(Video video, Path videoPath) throws Exception{
		finalizeUpload(video, videoPath);
	}
	
	private void finalizeUpload(Video video, Path videoPath) throws Exception {
		List<Integer> resList = new ArrayList<Integer>();
		for (int res : resolutionFactory.getResolutionList()) {
			if (res <= video.getHeight()) {
				resList.add(res);
			}
		}
		Collections.sort(resList);
		Path inputPath = videoPath.resolve("video.mp4");
		Path outputPath = videoPath.resolve(dir);
		processVideo(inputPath.toString(), outputPath.toString(), resList);
		System.out.println("uploading started");
		publishOnObjectStorage(video, outputPath, resList);
		System.out.println("uploading finished");

	}
	
	public void processVideo(String inputPath, String outputPath, List<Integer> resolutions)
			throws IOException, InterruptedException {
		for (int resolution : resolutions)
			runFfmpegScriptHLS(outputPath, inputPath, resolutionFactory.getTime(resolution),
					resolutionFactory.getHeight(resolution), resolutionFactory.getWidth(resolution),
					resolutionFactory.getVideoBitrate(resolution), resolutionFactory.getAudioBitrate(resolution));
		generateMasterPlaylist(outputPath);
	}
	
	private void runFfmpegScriptHLS(String outputPath, String inputPath, String segmentDuration,
			int resolutionHeight, int resolutionWidth, String videoBitrate, String audioBitrate)
			throws IOException, InterruptedException {
		ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", scriptHLSPath, inputPath.toString(),
				outputPath.toString(), segmentDuration, String.valueOf(resolutionHeight),
				String.valueOf(resolutionWidth), videoBitrate, audioBitrate);
		pb.inheritIO();
		Process process = pb.start();
		int exitCode = process.waitFor();
		if (exitCode != 0) {
			throw new RuntimeException("FFmpeg process failed with exit code " + exitCode);
		}
	}

	private void generateMasterPlaylist(String hlsRootPath) throws IOException, InterruptedException {

		ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", scriptMasterPath.toString(), hlsRootPath);

		pb.redirectErrorStream(true);
		Process process = pb.start();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
			String line;
			while ((line = reader.readLine()) != null) {
				System.out.println("[Script] " + line);
			}
		}

		int exitCode = process.waitFor();
		if (exitCode != 0) {
			throw new RuntimeException("Failed to generate master playlist. Exit code: " + exitCode);
		}
		System.out.println("Master playlist generated successfully at: " + hlsRootPath + ("master.m3u8"));
	}


	private void publishOnObjectStorage(Video video, Path HLSPath, List<Integer> resList) throws Exception {
		String streamVideoKey = generateStreamKeyHLS(video);

		Path masterPath = HLSPath.resolve("master.m3u8");
		uploadToMinio(masterPath, streamVideoKey + "/master.m3u8");

		for (int res : resList) {
			Path resDir = HLSPath.resolve(String.valueOf(res));
			if (Files.isDirectory(resDir)) {
				try (Stream<Path> files = Files.walk(resDir)) {
					files.filter(Files::isRegularFile).forEach(path -> {
						String relativePath = HLSPath.relativize(path).toString().replace("\\", "/"); // safety
						String objectKey = streamVideoKey + "/" + relativePath;
						uploadToMinio(path, objectKey);
					});
				}
			}
		}

	}
	private void uploadToMinio(Path filePath, String objectKey) {
		String contentType = filePath.getFileName().toString().toLowerCase().endsWith(".m3u8")
				? "application/vnd.apple.mpegurl"
				: "video/MP2T";
		try {
			minioClient.uploadObject(UploadObjectArgs.builder().bucket(bucket).object(objectKey)
					.filename(filePath.toString()).contentType(contentType) // uses file extension
																			// to guess type
					.build());
		} catch (Exception e) {
			System.err.println("Failed to upload " + objectKey + e.getMessage());
		}
	}

	private String generateStreamKeyHLS(Video video) {
		return streamFolderStorage + "/" + video.getId()+"/" + dir;
	}

}
