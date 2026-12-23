package com.leandrosnazareth.sistema;

import java.util.List;
import java.util.Locale;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PortalController {

	private static final List<Destination> DESTINATIONS = List.of(
		new Destination("ChatGPT pessoal", "Conta e site pessoal", "Integração indisponível"),
		new Destination("Gemini pessoal", "Conta e site pessoal", "Integração indisponível"),
		new Destination("Claude pessoal", "Conta e site pessoal", "Integração indisponível"),
		new Destination("Llama local", "Destino interno com Ollama", "Integração indisponível"),
		new Destination("Gemini corporativo", "Destino corporativo", "Integração indisponível")
	);

	@GetMapping("/")
	String home(Authentication authentication, Model model) {
		addIdentity(authentication, model);
		model.addAttribute("destinations", DESTINATIONS);
		return "portal/home";
	}

	@GetMapping("/admin")
	String adminOverview(Authentication authentication, Model model) {
		addIdentity(authentication, model);
		return "admin/overview";
	}

	private static void addIdentity(Authentication authentication, Model model) {
		String displayName = authentication.getName();
		if (authentication.getPrincipal() instanceof OidcUser oidcUser) {
			String name = oidcUser.getFullName();
			if (name != null && !name.isBlank()) {
				displayName = name;
			}
		}
		String firstName = displayName.trim().split("\\s+", 2)[0];
		String initials = displayName.trim().split("\\s+").length > 1
			? (displayName.trim().split("\\s+")[0].substring(0, 1)
				+ displayName.trim().split("\\s+")[1].substring(0, 1)).toUpperCase(Locale.ROOT)
			: displayName.substring(0, 1).toUpperCase(Locale.ROOT);
		boolean isAdmin = authentication.getAuthorities().stream()
			.map(GrantedAuthority::getAuthority)
			.anyMatch("ROLE_ADMIN"::equals);
		model.addAttribute("displayName", displayName);
		model.addAttribute("firstName", firstName);
		model.addAttribute("userInitials", initials);
		model.addAttribute("isAdmin", isAdmin);
	}

	private record Destination(String name, String description, String status) {}
}
