package com.leandrosnazareth.sistema;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Profile("dev-login")
public class LocalDevLoginController {

	@GetMapping("/login")
	String login() {
		return "login";
	}
}
