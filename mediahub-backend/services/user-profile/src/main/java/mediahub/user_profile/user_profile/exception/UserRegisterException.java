package mediahub.user_profile.user_profile.exception;

public class UserRegisterException extends RuntimeException {

    public UserRegisterException() {
        super("User registration failed");
    }

    public UserRegisterException(String message) {
        super(message);
    }

    public UserRegisterException(String message, Throwable cause) {
        super(message, cause);
    }

    public UserRegisterException(Throwable cause) {
        super(cause);
    }
}
