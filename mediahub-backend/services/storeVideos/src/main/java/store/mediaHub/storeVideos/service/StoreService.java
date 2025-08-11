package store.mediaHub.storeVideos.service;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.FileSystemUtils;

import io.minio.MinioClient;
import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import store.mediaHub.storeVideos.Factory.ResolutionFactory;
import store.mediaHub.storeVideos.configuration.ServiceConfiguration;
import store.mediaHub.storeVideos.model.Video;
import store.mediaHub.storeVideos.model.VideoInfo;
import store.mediaHub.storeVideos.repository.VideoRepository;

import mediahub.dto.ProcessVideoDTO;;

@Service
public class StoreService {

	@Autowired
	private VideoRepository videoRepository;

	@Autowired
	ServiceConfiguration configuration;

	private final Path localMergedDir = Paths.get("local-storage/merged-videos");

	@Autowired
	MinioClient minioClient;

	@Value("${minio.bucket}")
	private String bucket;

	private String uploadFolderStorage;

	@Autowired
	GenerateThumbnailsService generateThumbnailsService;

	@Autowired
	ConstarctVideoInfoService constarctVideoInfoService;

	@Autowired
	GenerateHLSService generateHLSService;

	@Autowired
	GeneratePosterService generatePosterService;

	@Autowired
	GeneratePreviewService generatePreviewService;

	@Autowired
	FetchUserInfoService fetchUserInfoService;

	@PostConstruct
	public void init() {
		uploadFolderStorage = configuration.getUploadFolderStorage();

	}

	@RabbitListener(queues = "video-queue")
	@Transactional(rollbackFor = Exception.class)
	public void store(ProcessVideoDTO processVideoDTO) throws Exception {
		System.out.println(processVideoDTO);
		Video video = mapUploadSessionToVideo(processVideoDTO);
		video = videoRepository.createVideoRecord(video);

		Path videoPath = localMergedDir.resolve(processVideoDTO.getUploadId());

		mergeChunks(processVideoDTO.getUploadId(), processVideoDTO.getTotalChunks(), videoPath);

		constarctVideoInfoService.run(video, videoPath);

		generateHLSService.run(video, videoPath);

		generateThumbnailsService.run(video, videoPath);

		generatePosterService.run(video, processVideoDTO, videoPath);

		generatePreviewService.run(video, processVideoDTO, videoPath);

		fetchUserInfoService.run(video, processVideoDTO, videoPath);

	}

	private Video mapUploadSessionToVideo(ProcessVideoDTO processVideoDTO) {
		Video video = new Video();
		video.setTitle(processVideoDTO.getTitle());
		video.setDescription(processVideoDTO.getDescription());
		video.setUploadTime(processVideoDTO.getUploadTime());
		video.setUploaderId(processVideoDTO.getUploaderId());
		video.setHasPoster(processVideoDTO.isHasPoster());
		return video;
	}

	public void mergeChunks(String uploadId, int totalChunks, Path videoPath) throws Exception {
		String chunkPrefix = String.format("%s/%s/chunks/", uploadFolderStorage, uploadId);
		System.out.println(bucket + " " + chunkPrefix);
		Files.createDirectories(videoPath);
		Path localMergedFile = videoPath.resolve("video.mp4");

		try (OutputStream outputStream = new BufferedOutputStream(Files.newOutputStream(localMergedFile))) {
			for (int chunkIndex = 0; chunkIndex < totalChunks; chunkIndex++) {
				String chunkKey = chunkPrefix + chunkIndex;

				try (InputStream inputStream = minioClient
						.getObject(GetObjectArgs.builder().bucket(bucket).object(chunkKey).build())) {
					inputStream.transferTo(outputStream);
				}
			}
		}

	}

}
