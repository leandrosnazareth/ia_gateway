package com.leandrosnazareth.sistema;

import java.util.List;
import java.util.Locale;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.leandrosnazareth.sistema.collaborator.AuthenticatedEmployeeLookup;
import com.leandrosnazareth.sistema.inference.LlamaGatewayHealth;
import com.leandrosnazareth.sistema.permissions.LlamaAccessAuthorizationService;

@Controller
public class PortalController {

	private final AuthenticatedEmployeeLookup authenticatedEmployeeLookup;
	private final LlamaAccessAuthorizationService llamaAccessAuthorizationService;
	private final LlamaGatewayHealth llamaGatewayHealth;

	PortalController(AuthenticatedEmployeeLookup authenticatedEmployeeLookup,
			LlamaAccessAuthorizationService llamaAccessAuthorizationService,
			LlamaGatewayHealth llamaGatewayHealth) {
		this.authenticatedEmployeeLookup = authenticatedEmployeeLookup;
		this.llamaAccessAuthorizationService = llamaAccessAuthorizationService;
		this.llamaGatewayHealth = llamaGatewayHealth;
	}

	@GetMapping("/")
	String home(Authentication authentication, Model model) {
		addIdentity(authentication, model);
		model.addAttribute("destinations", destinations(authentication));
		return "portal/home";
	}

	private List<Destination> destinations(Authentication authentication) {
		var employee = authenticatedEmployeeLookup.find(authentication);
		boolean llamaAllowed = employee
			.map(record -> llamaAccessAuthorizationService.isAllowed(record.getId()))
			.orElse(false);
		return List.of(
			new Destination("ChatGPT pessoal", "Conta e site pessoal", null,
				"Integração indisponível"),
			new Destination("Gemini pessoal", "Conta e site pessoal", null,
				"Integração indisponível"),
			new Destination("Claude pessoal", "Conta e site pessoal", null,
				"Integração indisponível"),
			llamaDestination(llamaAllowed),
			new Destination("Gemini corporativo", "Destino corporativo", null,
				"Integração indisponível")
		);
	}

	private Destination llamaDestination(boolean llamaAllowed) {
		return new Destination("Llama local", "Destino interno com Ollama",
			llamaAllowed ? "Acesso liberado" : "Acesso não liberado",
			llamaGatewayHealth.isAvailable() ? "Integração disponível" : "Integração indisponível");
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

	private record Destination(String name, String description, String accessStatus,
			String availabilityStatus) {}
}
