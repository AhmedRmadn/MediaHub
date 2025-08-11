package mediahub.stream_service.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import mediahub.stream_service.model.Video;
import mediahub.stream_service.repository.row_mapper.VideoRowMapper;

@Repository
public class VideoRepository {

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	VideoRowMapper videoRowMapper;

	public Video getVideoById(String videoId) {
		String query = "select * from videos where id = ?";
		List<Video> results = jdbcTemplate.query(query, videoRowMapper, videoId);
		return results.isEmpty() ? null : results.get(0);
	}

	public List<Video> getAll() {
		String query = "select * from videos";
		List<Video> results = jdbcTemplate.query(query, videoRowMapper);
		return results;
	}

	public List<Video> getUserVideosByUserId(String userId) {
		String query = "select * from videos WHERE uploader_id = ?";
		List<Video> results = jdbcTemplate.query(query, videoRowMapper, userId);
		return results;
	}
	
	public List<Video> getUserVideosByUserUserName(String userName) {
		String query = "select * from videos WHERE uploader_user_name = ?";
		List<Video> results = jdbcTemplate.query(query, videoRowMapper, userName);
		return results;
	}

}
