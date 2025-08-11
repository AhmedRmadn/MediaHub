package store.mediaHub.storeVideos.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import store.mediaHub.storeVideos.Factory.ResolutionFactory;
import store.mediaHub.storeVideos.configuration.ServiceConfiguration;
import store.mediaHub.storeVideos.model.Video;
import store.mediaHub.storeVideos.model.VideoInfo;
import store.mediaHub.storeVideos.repository.VideoRepository;

@Service
public class ConstarctVideoInfoService {
	
	@Autowired
	ServiceConfiguration configuration;
	@Autowired
	ResolutionFactory resolutionFactory;
	@Autowired
	private VideoRepository videoRepository;

	private String scriptVideoResolutionPath;
	@PostConstruct
	public void init() {
		this.scriptVideoResolutionPath = Paths.get(configuration.getScriptVideoResolution()).toAbsolutePath()
				.toString();
	}
	
	public void run(Video video, Path videoPath) throws Exception{
		VideoInfo videoInfo = getVideoInfo(videoPath.resolve("video.mp4").toString());
		video.setDuration(videoInfo.getDuration());
		video.setWidth(videoInfo.getWidth());
		video.setHeight(videoInfo.getHeight());
		video = videoRepository.updateVideoInfo(video);
	}
	
	
	public VideoInfo getVideoInfo(String vidPath) throws InterruptedException, IOException {
		System.out.println(scriptVideoResolutionPath+" vidinfo");
		ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", scriptVideoResolutionPath, vidPath);
		System.out.println(vidPath);
		System.out.println(scriptVideoResolutionPath);
		pb.redirectErrorStream(true);
		Process process = pb.start();

		BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
		String line;
		Integer width = null, height = null;
		Double duration = null;
		while ((line = reader.readLine()) != null) {
			System.out.println(line);
			if (line.startsWith("width=")) {
				width = Integer.parseInt(line.substring(6));
			} else if (line.startsWith("height=")) {
				height = Integer.parseInt(line.substring(7));
			} else if (line.startsWith("duration=")) {
				duration = Double.parseDouble(line.substring(9));
			}
		}

		process.waitFor();
		reader.close();
		if (width != null && height != null && duration != null) {
			VideoInfo videoInfo = new VideoInfo();
			videoInfo.setDuration(duration);
			int minDiff = Integer.MAX_VALUE;
			for (int h : resolutionFactory.getResolutionList()) {
				int diff = Math.abs(h - height);
				if (diff <= minDiff) {
					minDiff = diff;
					videoInfo.setHeight(h);
				}
			}
			videoInfo.setWidth(resolutionFactory.getWidth(videoInfo.getHeight()));
			return videoInfo;
		} else {
			throw new RuntimeException("Could not parse all values from ffprobe output.");
		}

	}

}
