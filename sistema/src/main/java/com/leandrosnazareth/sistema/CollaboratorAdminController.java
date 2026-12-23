package com.leandrosnazareth.sistema;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.leandrosnazareth.sistema.collaborator.Employee;
import com.leandrosnazareth.sistema.collaborator.EmployeeRepository;
import com.leandrosnazareth.sistema.permissions.LlamaAccessAuthorizationService;
import com.leandrosnazareth.sistema.permissions.PermissionAdministrationService;

@Controller
public class CollaboratorAdminController {

	private static final int PAGE_SIZE = 20;

	private final EmployeeRepository employeeRepository;
	private final LlamaAccessAuthorizationService authorizationService;
	private final PermissionAdministrationService permissionAdministrationService;

	public CollaboratorAdminController(EmployeeRepository employeeRepository,
			LlamaAccessAuthorizationService authorizationService,
			PermissionAdministrationService permissionAdministrationService) {
		this.employeeRepository = employeeRepository;
		this.authorizationService = authorizationService;
		this.permissionAdministrationService = permissionAdministrationService;
	}

	@GetMapping("/admin/colaboradores")
	String collaborators(@RequestParam(defaultValue = "") String q,
			@RequestParam(defaultValue = "all") String access,
			@RequestParam(defaultValue = "name") String sort,
			@RequestParam(defaultValue = "0") int page, Authentication authentication,
			Model model) {
		String query = q == null || q.isBlank() ? null : q.trim();
		Boolean allowed = switch (access) {
			case "allowed" -> true;
			case "denied" -> false;
			default -> null;
		};
		String safeSort = switch (sort) {
			case "department" -> "department";
			case "updated" -> "updated";
			default -> "name";
		};
		Sort ordering = switch (safeSort) {
			case "department" -> Sort.by("department").ascending().and(Sort.by("displayName").ascending());
			case "updated" -> Sort.by("updatedAt").descending();
			default -> Sort.by("displayName").ascending();
		};
		PageRequest pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, ordering);
		Page<Employee> result;
		if (allowed == null) {
			result = query == null ? employeeRepository.findAll(pageable)
				: employeeRepository.findByDisplayNameContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
					query, query, pageable);
		} else if (allowed) {
			result = query == null
				? employeeRepository.findWithLlamaAccess(LlamaAccessAuthorizationService.DESTINATION, pageable)
				: employeeRepository.searchWithLlamaAccess(query,
					LlamaAccessAuthorizationService.DESTINATION, pageable);
		} else {
			result = query == null
				? employeeRepository.findWithoutLlamaAccess(LlamaAccessAuthorizationService.DESTINATION, pageable)
				: employeeRepository.searchWithoutLlamaAccess(query,
					LlamaAccessAuthorizationService.DESTINATION, pageable);
		}
		List<EmployeeRow> rows = result.getContent().stream()
			.map(employee -> new EmployeeRow(employee,
				authorizationService.isAllowed(employee.getId())))
			.toList();
		addIdentity(authentication, model);
		model.addAttribute("rows", rows);
		model.addAttribute("employeesPage", result);
		model.addAttribute("q", query == null ? "" : query);
		model.addAttribute("access", allowed == null ? "all" : allowed ? "allowed" : "denied");
		model.addAttribute("sort", safeSort);
		return "admin/collaborators";
	}

	@PostMapping("/admin/colaboradores/llama")
	String changeLlamaAccess(@RequestParam Long employeeId,
			@RequestParam boolean allowed, @RequestParam String justification,
			Authentication authentication, RedirectAttributes redirectAttributes) {
		try {
			permissionAdministrationService.setLlamaAccess(authentication, employeeId,
				allowed, justification);
			redirectAttributes.addFlashAttribute("successMessage",
				allowed ? "Acesso ao Llama local concedido." : "Acesso ao Llama local revogado.");
		} catch (IllegalArgumentException invalidRequest) {
			redirectAttributes.addFlashAttribute("errorMessage", invalidRequest.getMessage());
		}
		return "redirect:/admin/colaboradores";
	}

	private static void addIdentity(Authentication authentication, Model model) {
		String displayName = authentication.getName();
		String first = displayName.trim().split("\\s+", 2)[0];
		String initials = displayName.trim().split("\\s+").length > 1
			? (displayName.trim().split("\\s+")[0].substring(0, 1)
				+ displayName.trim().split("\\s+")[1].substring(0, 1)).toUpperCase(Locale.ROOT)
			: first.substring(0, 1).toUpperCase(Locale.ROOT);
		model.addAttribute("displayName", displayName);
		model.addAttribute("firstName", first);
		model.addAttribute("userInitials", initials);
		model.addAttribute("isAdmin", true);
	}

	record EmployeeRow(Employee employee, boolean llamaAllowed) {}
}
