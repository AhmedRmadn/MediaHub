package mediahub.user_auth.user_auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginRequest {

	@NotBlank(message = "Email is required")
	@Email(message = "Email must be valid")
	@Size(max = 50, message = "Email must not exceed 50 characters")
	private String email;

	@NotBlank(message = "Password is required")
	@Size(min = 8, max = 255, message = "Password must be at least 8 characters long")
	private String password;

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}
