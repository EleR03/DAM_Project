package org.elide.events.application.rest;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Deep links of the React application (served by this same server in production). */
@Controller
public class SpaController {
	@GetMapping({ "/auth/**", "/events/**", "/admin/**", "/organizer/**", "/checkout/**", "/tickets/**", "/profile/**", "/map/**" })
	public String index() {
		return "forward:/index.html";
	}
}
