package mediahub.user_profile.user_profile.exception;

public class UserProfileUpdateException extends RuntimeException{
	
    public UserProfileUpdateException() {
        super("updating user profile failed");
    }

    public UserProfileUpdateException(String message) {
        super(message);
    }

    public UserProfileUpdateException(String message, Throwable cause) {
        super(message, cause);
    }

    public UserProfileUpdateException(Throwable cause) {
        super(cause);
    }

}
