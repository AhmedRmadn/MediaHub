package mediahub.user_profile.user_profile.service;

import io.minio.ListObjectsArgs;
import io.minio.MinioClient;
import io.minio.Result;
import io.minio.messages.Item;
import jakarta.annotation.PostConstruct;
import mediahub.user_profile.user_profile.configuration.ServiceConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class FetchUserImageService {

	@Autowired
	ServiceConfiguration configuration;

	private String userFolderStorage;

	private String MinIOHostUrl;

	private String bucket;

	@Autowired
	private MinioClient minioClient;

	@Value("${minio.bucket}")
	private String storageBucket;

	@PostConstruct
	public void init() {
		this.userFolderStorage = configuration.getUserFolderStorage();
		this.MinIOHostUrl = configuration.getMinIOHostUrl();
		this.bucket = configuration.getBucket();
	}

	public String getUserProfileImageUrl(String userId) {
		return getProfileImageUrl(userId, "profile");
	}

	public String getUserCoverImageUrl(String userId) {
		return getProfileImageUrl(userId, "cover");
	}

	public String getObjectNameWithPrefix(String userId, String prefixString) {
		String prefixPath = String.format("%s/%s/", userFolderStorage, userId);
		try {
			Iterable<Result<Item>> results = minioClient.listObjects(
					ListObjectsArgs.builder().bucket(storageBucket).prefix(prefixPath).recursive(false).build());

			for (Result<Item> result : results) {
				Item item = result.get();
				String objectName = item.objectName();

				if (objectName.startsWith(prefixPath + prefixString)) {
					return objectName;
				}
			}
			return null; // no profile file found

		} catch (Exception e) {
			throw new RuntimeException("Error fetching profile image from MinIO", e);
		}
	}

	private String getProfileImageUrl(String userId, String prefixString) {
		String objectName = getObjectNameWithPrefix(userId, prefixString);
		if (objectName != null)
			return String.format("%s/%s/%s", MinIOHostUrl, bucket, objectName);
		return null;

	}

}
