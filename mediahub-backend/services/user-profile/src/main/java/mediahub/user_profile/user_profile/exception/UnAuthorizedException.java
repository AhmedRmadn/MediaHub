package mediahub.user_profile.user_profile.exception;

public class UnAuthorizedException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public UnAuthorizedException(String message) {
		super(message);
	}

}
