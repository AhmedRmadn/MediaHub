package mediahub.stream_service.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import mediahub.DTO.StreamingPreviewResponseDTO;
import mediahub.DTO.StreamingVideoResponseDTO;
import mediahub.stream_service.Factory.ResolutionFactory;
import mediahub.stream_service.configuration.ServiceConfiguration;
import mediahub.stream_service.model.Video;
import mediahub.stream_service.repository.VideoRepository;

@Service
public class StreamService {

	@Autowired
	VideoRepository videoRepository;

	@Autowired
	ResolutionFactory resolutionFactory;

	@Autowired
	ServiceConfiguration configuration;

	@Autowired
	MinIOService minIOService;
	
	@Autowired
	FetchUserImageService imageService;

//	/*
//	 * http://localhost:8080/hls/75939af5-31a8-4699-9cf2-d908b552ca45/master.m3u8
//	 * 
//	 * 
//	 */
////	private final String HLSPath = "http://localhost:8080/MEDIA-SERVICE/hls/";
//	private String mediaUrl;
//
//	@PostConstruct
//	public void init() {
//		mediaUrl = configuration.getMediaUrl();
//	}
//
//	public SreamingResponeDTO getStreamingResponse(String videoId) {
//		Video video = videoRepository.getVideoById(videoId);
//		SreamingResponeDTO sreamingResponeDTO = new SreamingResponeDTO();
//		sreamingResponeDTO.setVideoId(video.getVideoId());
//		sreamingResponeDTO.setTitle(video.getTitle());
//		sreamingResponeDTO.setDescription(video.getDescription());
//		sreamingResponeDTO.setDuration(video.getDuration());
//		sreamingResponeDTO.setUploadTime(video.getUploadTime());
//		sreamingResponeDTO.setUploaderId(video.getUploaderId());
//		sreamingResponeDTO.setUrl(generateUrl(video));
//		sreamingResponeDTO.setResolutions(getResolutions(video));
//		return sreamingResponeDTO;
//	}
//
//	private String generateUrl(Video video) {
//		return mediaUrl + video.getVideoId() + "/master.m3u8";
//	}
//
//	private List<Integer> getResolutions(Video video) {
//		List<Integer> resList = new ArrayList<Integer>();
//		for (int res : resolutionFactory.getResolutionList()) {
//			if (res <= video.getHeight()) {
//				resList.add(res);
//			}
//		}
//		Collections.sort(resList);
//		return resList;
//	}


	public StreamingVideoResponseDTO getVideo(String videoId) {
		Video video = videoRepository.getVideoById(videoId);
		if (video == null) {
			throw new RuntimeException("invalid video id");
		}
		StreamingVideoResponseDTO streamingVideoResponseDTO = new StreamingVideoResponseDTO();
		streamingVideoResponseDTO.setId(video.getId());
		streamingVideoResponseDTO.setTitle(video.getTitle());
		streamingVideoResponseDTO.setDuration(convertDuration(video.getDuration()));
		streamingVideoResponseDTO.setUploaderUserName(video.getUploaderUserName());
		streamingVideoResponseDTO.setUploaderFirstName(video.getUploaderFirstName());
		streamingVideoResponseDTO.setUploaderLastName(video.getUploaderLastName());
		streamingVideoResponseDTO.setDescription(video.getDescription());
		streamingVideoResponseDTO.setVideoUrl(minIOService.generateUrl(videoId+"/hls/master.m3u8"));
		if (video.isHasPoster())
			streamingVideoResponseDTO.setPosterUrl(minIOService.generateUrl(videoId+"/poster/video_poster.jpg"));
		streamingVideoResponseDTO.setThumbnailsUrl(minIOService.generateUrl(videoId+"/thumbnails/thumbnails.vtt"));
		streamingVideoResponseDTO.setUploadTime(convertDateTime(video.getUploadTime()));		
		streamingVideoResponseDTO.setUploaderAvatar(imageService.getUserProfileImageUrl(video.getUploaderId()));
		return streamingVideoResponseDTO;
	}
	
	private String convertDuration(double durationInSeconds) {
	    int totalSeconds = (int) Math.round(durationInSeconds);
	    int hours = totalSeconds / 3600;
	    int minutes = (totalSeconds % 3600) / 60;
	    int seconds = totalSeconds % 60;

	    if (hours > 0) {
	        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
	    } else {
	        return String.format("%02d:%02d", minutes, seconds);
	    }
	}
	
	private String convertDateTime(Timestamp uploadTime) {
	    long now = System.currentTimeMillis();
	    long diffMillis = now - uploadTime.getTime();

	    long seconds = diffMillis / 1000;
	    long minutes = seconds / 60;
	    long hours = minutes / 60;
	    long days = hours / 24;
	    long months = days / 30;
	    long years = days / 365;

	    if (seconds < 60) {
	        return seconds + " seconds ago";
	    } else if (minutes < 60) {
	        return minutes + (minutes == 1 ? " minute ago" : " minutes ago");
	    } else if (hours < 24) {
	        return hours + (hours == 1 ? " hour ago" : " hours ago");
	    } else if (days < 30) {
	        return days + (days == 1 ? " day ago" : " days ago");
	    } else if (months < 12) {
	        return months + (months == 1 ? " month ago" : " months ago");
	    } else {
	        return years + (years == 1 ? " year ago" : " years ago");
	    }
	}


	



	public List<StreamingPreviewResponseDTO> getAll() {
		List<Video> videos = videoRepository.getAll();
		List<StreamingPreviewResponseDTO> res = new ArrayList<>();
		for(Video video : videos) {
			StreamingPreviewResponseDTO dto = new StreamingPreviewResponseDTO();
			dto.setId(video.getId());
			dto.setTitle(video.getTitle());
			dto.setDuration(convertDuration(video.getDuration()));
			dto.setUploaderFirstName(video.getUploaderFirstName());
			dto.setUploaderLastName(video.getUploaderLastName());
			dto.setPosterUrl(minIOService.generateUrl(video.getId()+"/poster/preview_poster.jpg"));
			dto.setPreviewUrl(minIOService.generateUrl(video.getId()+"/preview/preview.mp4"));
			dto.setUploadTime(convertDateTime(video.getUploadTime()));
			dto.setUploaderAvatar(imageService.getUserProfileImageUrl(video.getUploaderId()));
			dto.setUploaderUserName(video.getUploaderUserName());
			res.add(dto);
		}
		return res;
	}

	public List<StreamingPreviewResponseDTO> getUserVideosByUserId(String userId) {
		List<Video> videos = videoRepository.getUserVideosByUserId(userId);
		List<StreamingPreviewResponseDTO> res = new ArrayList<>();
		for(Video video : videos) {
			StreamingPreviewResponseDTO dto = new StreamingPreviewResponseDTO();
			dto.setId(video.getId());
			dto.setTitle(video.getTitle());
			dto.setDuration(convertDuration(video.getDuration()));
			dto.setUploaderFirstName(video.getUploaderFirstName());
			dto.setUploaderLastName(video.getUploaderLastName());
			dto.setPosterUrl(minIOService.generateUrl(video.getId()+"/poster/preview_poster.jpg"));
			dto.setPreviewUrl(minIOService.generateUrl(video.getId()+"/preview/preview.mp4"));
			dto.setUploadTime(convertDateTime(video.getUploadTime()));
			dto.setUploaderAvatar(imageService.getUserProfileImageUrl(video.getUploaderId()));
			dto.setUploaderUserName(video.getUploaderUserName());
			res.add(dto);
		}
		return res;
	}
	
	public List<StreamingPreviewResponseDTO> getUserVideosByUserName(String userName) {
		List<Video> videos = videoRepository.getUserVideosByUserUserName(userName);
		List<StreamingPreviewResponseDTO> res = new ArrayList<>();
		for(Video video : videos) {
			StreamingPreviewResponseDTO dto = new StreamingPreviewResponseDTO();
			dto.setId(video.getId());
			dto.setTitle(video.getTitle());
			dto.setDuration(convertDuration(video.getDuration()));
			dto.setUploaderFirstName(video.getUploaderFirstName());
			dto.setUploaderLastName(video.getUploaderLastName());
			dto.setPosterUrl(minIOService.generateUrl(video.getId()+"/poster/preview_poster.jpg"));
			dto.setPreviewUrl(minIOService.generateUrl(video.getId()+"/preview/preview.mp4"));
			dto.setUploadTime(convertDateTime(video.getUploadTime()));
			dto.setUploaderAvatar(imageService.getUserProfileImageUrl(video.getUploaderId()));
			dto.setUploaderUserName(video.getUploaderUserName());
			res.add(dto);
		}
		return res;
	}

}
