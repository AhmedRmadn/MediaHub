package store.mediaHub.storeVideos.repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import store.mediaHub.storeVideos.model.Video;

@Repository
public class VideoRepository {

	@Autowired
	JdbcTemplate jdbcTemplate;

	private String generateVideoId() {
		return "video_" + UUID.randomUUID().toString();
	}

	public Video createVideoRecord(Video video) {
		String videoId = generateVideoId();
		video.setId(videoId);

		String query = """
				INSERT INTO videos
				(id, title, description, upload_time, uploader_id, has_poster)
				VALUES (?, ?, ?, ?, ?,?)
				""";

		int rowsAffected = jdbcTemplate.update(query, video.getId(), video.getTitle(), video.getDescription(),
				video.getUploadTime(), video.getUploaderId(), video.isHasPoster());
		if (rowsAffected > 0) {
			return video;
		} else {
			throw new RuntimeException("could not insert video");
		}
	}

	public Video updateVideoInfo(Video video) {

		String query = """
				UPDATE videos SET
				duration = ?, width = ?, height = ?
				WHERE id = ?
				""";

		int rowsAffected = jdbcTemplate.update(query, video.getDuration(), video.getWidth(), video.getHeight(),
				video.getId());

		if (rowsAffected > 0) {
			return video;
		} else {
			throw new RuntimeException("could not insert video");
		}
	}

	public void updateUploaderInfo(Video video) {
		String query = """
				UPDATE videos SET
				uploader_first_name = ?, uploader_last_name = ?, uploader_user_name = ?
				WHERE id = ?
				""";
		int rowsAffected = jdbcTemplate.update(query, video.getUploaderFirstName(), video.getUploaderLastName(),
				video.getUploaderUserName(),video.getId());

		if (rowsAffected != 1) {
			throw new RuntimeException("could not insert video");
		}
	}
}
