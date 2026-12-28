package com.leandrosnazareth.sistema.collaborator;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class LocalDevLoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

	private final EmployeeProvisioningService employeeProvisioningService;

	public LocalDevLoginSuccessHandler(EmployeeProvisioningService employeeProvisioningService) {
		this.employeeProvisioningService = employeeProvisioningService;
	}

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {
		employeeProvisioningService.provisionLocalDevelopmentUser(authentication.getName());
		super.onAuthenticationSuccess(request, response, authentication);
	}
}
