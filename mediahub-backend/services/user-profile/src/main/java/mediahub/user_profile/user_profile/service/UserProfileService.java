package mediahub.user_profile.user_profile.service;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import jakarta.annotation.PostConstruct;
import mediahub.dto.FetchUserInfoRespone;
import mediahub.dto.UserProfileResponse;
import mediahub.user_profile.user_profile.configuration.ServiceConfiguration;
import mediahub.user_profile.user_profile.exception.MinIOException;
import mediahub.user_profile.user_profile.mapper.UserProfileToUserProfileResponse;
import mediahub.user_profile.user_profile.model.UserProfile;
import mediahub.user_profile.user_profile.repository.UserProfileRepository;
import mediahub.user_profile.user_profile.request.SignupRequest;

@Service
public class UserProfileService {

	@Autowired
	UserProfileRepository userProfileRepository;

	@Autowired
	UserProfileToUserProfileResponse userProfileToUserProfileResponse;

	@Autowired
	ServiceConfiguration configuration;

	@Autowired
	FetchUserImageService imageService;

	@Autowired
	private MinioClient minioClient;

	@Value("${minio.bucket}")
	private String storageBucket;

	private String userFolderStorage;

	@PostConstruct
	public void init() {
		userFolderStorage = configuration.getUserFolderStorage();
	}

	public void createUserProfile(SignupRequest signupRequest) {
		UserProfile userProfile = new UserProfile();
		userProfile.setUserId(signupRequest.getUserId());
		userProfile.setEmail(signupRequest.getEmail());
		userProfile.setFirstName(signupRequest.getFirstName());
		userProfile.setLastName(signupRequest.getLastName());
		userProfile.setAge(signupRequest.getAge());
		userProfile = userProfileRepository.save(userProfile);
	}

	public UserProfileResponse getUserProfileByUserId(String userId) {
		UserProfile userProfile = userProfileRepository.findUserProfileByUserId(userId);
		UserProfileResponse response = userProfileToUserProfileResponse.mapper(userProfile);
		response.setAvatarUrl(imageService.getUserProfileImageUrl(userId));
		response.setCoverUrl(imageService.getUserCoverImageUrl(userId));
		return response;
	}

	public UserProfileResponse getUserProfileByUserName(String userName) {
		UserProfile userProfile = userProfileRepository.findUserProfileByUserName(userName);
		UserProfileResponse response = userProfileToUserProfileResponse.mapper(userProfile);
		response.setAvatarUrl(imageService.getUserProfileImageUrl(userProfile.getUserId()));
		response.setCoverUrl(imageService.getUserCoverImageUrl(userProfile.getUserId()));
		return response;
	}

	public FetchUserInfoRespone fetchNameOfUser(String userId) {
		UserProfile userProfile = userProfileRepository.findUserProfileByUserId(userId);
		FetchUserInfoRespone fetchUserInfoRespone = new FetchUserInfoRespone();
		fetchUserInfoRespone.setFirstName(userProfile.getFirstName());
		fetchUserInfoRespone.setLastName(userProfile.getLastName());
		fetchUserInfoRespone.setUserName(userProfile.getUserName());
		return fetchUserInfoRespone;
	}

	public void deleteImage(String userId, String prefixString) {
		String objectName = imageService.getObjectNameWithPrefix(userId, prefixString);
		if (objectName == null) {
			return; // no file found with that prefix
		}

		try {
			minioClient.removeObject(RemoveObjectArgs.builder().bucket(storageBucket).object(objectName).build());
			System.out.println("Deleted: " + objectName);
		} catch (Exception e) {
			throw new RuntimeException("Failed to delete image from MinIO", e);
		}
	}

	public void updateProfileImage(MultipartFile profileImage, String userId) {
		String prefix = "profile";
		deleteImage(userId, prefix);
		String objectStorage = generateUploadStorageKeyProfile(userId , prefix);
		try {
			minioClient.putObject(PutObjectArgs.builder().bucket(storageBucket).object(objectStorage)
					.stream(profileImage.getInputStream(), profileImage.getSize(), -1).contentType("image/jpeg")
					.build());
		} catch (Exception e) {
			throw new MinIOException("Failed to update profile Image", e);
		}

	}

	public void updateCoverImage(MultipartFile coverImage, String userId) {
		String prefix = "cover";
		deleteImage(userId, prefix);
		String objectStorage = generateUploadStorageKeyProfile(userId,prefix);
		try {
			minioClient.putObject(PutObjectArgs.builder().bucket(storageBucket).object(objectStorage)
					.stream(coverImage.getInputStream(), coverImage.getSize(), -1).contentType("image/jpeg").build());
		} catch (Exception e) {
			throw new MinIOException("Failed to update profile Image", e);
		}

	}

	private String generateUploadStorageKeyProfile(String userId, String prefix) {
		return userFolderStorage + "/" + userId + "/" + generateImageId(prefix);
	}

	private String generateImageId(String prefix) {
		String uuid = UUID.randomUUID().toString().substring(0, 8); // Optional: shorter UUID
		return String.format("%s-%s.jpg",prefix, uuid);
	}

}
