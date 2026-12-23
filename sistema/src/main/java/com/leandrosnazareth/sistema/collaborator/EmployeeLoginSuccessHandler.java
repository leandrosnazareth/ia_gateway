package com.leandrosnazareth.sistema.collaborator;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class EmployeeLoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

	private final EmployeeProvisioningService employeeProvisioningService;

	public EmployeeLoginSuccessHandler(EmployeeProvisioningService employeeProvisioningService) {
		this.employeeProvisioningService = employeeProvisioningService;
	}

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {
		if (authentication.getPrincipal() instanceof OidcUser oidcUser) {
			employeeProvisioningService.provision(oidcUser);
		}
		super.onAuthenticationSuccess(request, response, authentication);
	}
}
