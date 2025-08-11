package mediahub.media_service.media_service;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {
	
	@GetMapping("/test")
	public String test(@RequestHeader Map<String, String> headers) {
		System.out.println(headers);
		return headers.toString();
	}

}
